- 一个nft拍卖合约NftAuction.sol，该合约可以同时拍卖多个nft，每个nft的拥有者不一样，每个nft拍卖都有截止时间，每次拍卖时出价者比上出价者高则拍卖成功，等到拍卖结束后会把nft拥有者的nft转给最高出价者，同时把eth转给拥有者；
- 此版本除了支持eth，还支持erc20代币参与拍卖；
```
pragma solidity ^0.8;
import "@openzeppelin/contracts-upgradeable/proxy/utils/Initializable.sol";
import "@openzeppelin/contracts/token/ERC721/IERC721.sol";
import "@openzeppelin/contracts/token/ERC20/IERC20.sol";
import "@openzeppelin/contracts/token/ERC20/utils/SafeERC20.sol";
import {AggregatorV3Interface} from "@chainlink/contracts/src/v0.8/shared/interfaces/AggregatorV3Interface.sol";

//定义标准的 NFT 合约应具备的一组函数，接口定义的函数出入参与底层函数出入参一致即可不用显式实现该接口函数，调用时编译器会正常处理底层函数调用，底层调用依旧匹配 safeTransferFrom 的选择器
// interface IERC721 {
//     function safeTransferFrom(
//         address from,
//         address to,
//         uint256 tokenId
//     ) external;
// }

contract NftAuctionV3 is Initializable {
    using SafeERC20 for IERC20;
    struct Auction {
        address owner; //nft拍卖拥有者
        uint256 startTime; //拍卖开始时间
        uint256 durationTime; //拍卖持续时间
        //uint256 startPrice; //拍卖最小起始价
        bool isEnd; //拍卖是否结束，冗余字段
        address highestBidderAddr; //最高出价者
        uint256 highestBidPriceAmount; //最高出价多少枚代币
        address tokenAddress; //币种合约（每个币种的合约地址不一样）
        address nftAddress; //nft地址（这个地址不是单个nft地址，而是NFT集合的地址=部署的.sol合约地址，该地址有创建单个nft的方法）
        uint256 nftId; //nft的id
    }
    mapping(uint256 => Auction) public auctions; //所有的拍卖信息
    uint256 public nextActionId; //下一个拍卖的id
    address public admin; //管理员
    //喂价对象，支持多个币种对美元的喂价
    mapping(address => AggregatorV3Interface) public priceFeeds; //每种代币兑换美元的价格，address=币种合约地址，AggregatorV3Interface=币种对美元的喂价对象

    // constructor() {
    //     admin = msg.sender;
    // }

    //代替constructor()：合约升级
    function initialize() public initializer {
        admin = msg.sender;
    }

    //设置某个币种对应多少美元，_token=币种合约地址，_priceFeed=币种对美元USD的喂价合约地址(可以在https://docs.chain.link/data-feeds/price-feeds/addresses 查询）
    //可以用【address(0)，eth对美元USD的喂价合约地址】代表eth兑换美元的键值对
    function setPriceFeed(address _token, address _priceFeed) external {
        //_token=币种合约地址，AggregatorV3Interface=币种对美元的喂价对象，通过该对象可以获取到1个该代币可以兑换多少美元
        priceFeeds[_token] = AggregatorV3Interface(_priceFeed);
    }

    //获取某个币种对应多少美元，传入币种合约地址
    //返回值为 uint256，价格单位是美元的8位小数（Chainlink 常用 8 位）
    function getLatestPrice(address _token) public view returns (uint256) {
        AggregatorV3Interface priceFeed = priceFeeds[_token];
        require(address(priceFeed) != address(0), "price feed not set");
        (, int256 answer, , , ) = priceFeed.latestRoundData();
        require(answer > 0, "invalid price");
        return uint256(answer);
    }

    //创建一个拍卖
    function createAuction(
        uint256 _durationTime,
        //uint256 _startPrice,
        address _nftAddress, //nft集合地址=sol文件部署后的合约地址
        uint256 _nftId //nft集合里面某个nft的编号
    ) external {
        //校验
        require(_durationTime > 0, "Invalid duration");
        //require(_startPrice > 0, "Invalid start price");

        //授予nft集合里面的编号为_nftId的权限给当前合约，当前合约=address(this)，_nftAddress=nft集合地址
        //调用nft集合的approve方法，授权当前合约可以操作编号为_nftId的nft
        //调用approve方法的前提是调用者必须是nft拥有者或者被授权者，否则会报错
        //调用approve方法的前提是nft集合合约必须实现了IERC721接口
        //IERC721(_nftAddress).approve(address(this), _nftId);

        //校验通过，保存一个新的拍卖信息
        auctions[nextActionId] = Auction({
            owner: msg.sender,
            startTime: block.timestamp,
            durationTime: _durationTime,
            //startPrice: _startPrice, //拍卖最小起始价
            isEnd: false,
            highestBidderAddr: address(0), //初始地址0x000
            highestBidPriceAmount: 0, //最高出价多少枚代币，0枚
            tokenAddress: address(0), //币种合约地址，初始地址0x000
            nftAddress: _nftAddress,
            nftId: _nftId
        });
        nextActionId++;
    }

    //参与拍卖：加入喂价功能支持erc20资产,参与第_actionId个拍卖，付款amount个_tokenAddress代币
    //ERC‑20：可替代代币（USDT、USDC、DAI、UNI、LINK、WETH等，eth不是erc20资产但是WETH是）
    //ERC‑721：不可替代代币（NFT）
    //ERC‑1155：混合（支持同质/非同质代币）
    //参与拍卖前必须先调用setPriceFeed传入（代币合约地址，代币兑换美元的喂价合约地址）设置好每种代币兑换美元的价格
    function bid(
        uint256 _actionId,
        uint amount, //出价多少枚代币
        address _tokenAddress //代币合约地址
    ) external payable {
        Auction storage nowAuction = auctions[_actionId];
        //校验:拍卖是否结束，拍卖价格是否大于前一个人
        require(
            nowAuction.isEnd == false &&
                block.timestamp <
                nowAuction.startTime + nowAuction.durationTime,
            "Aution is end!"
        );

        uint payValue;
        //把当前出价换成美元，判断是否erc20资产：通俗约定代币地址传入0x0...0（前端传入ethers.constants.AddressZero等价于address(0)）代表使用eth支付，否则使用erc20代币支付，ETH本身没有合约地址
        if (_tokenAddress != address(0)) {
            //使用erc20资产支付
            payValue = (amount * getLatestPrice(_tokenAddress)) / 1e8; //当前出价折合多少美元，getLatestPrice返回价格单位是美元的8位小数
        } else {
            //使用eth支付，msg.value单位是wei
            require(msg.value > 0, "send ETH or specify token");
            payValue = (msg.value * uint(getLatestPrice(address(0)))) / 1e8; //当前出价折合多少美元，getLatestPrice返回价格单位是美元的8位小数
        }
        //把最高出价换成美元
        uint256 highestBidPriceValue = (nowAuction.highestBidPriceAmount *
            getLatestPrice(nowAuction.tokenAddress)) / 1e8;

        //比较当前出价是否大于最高出价
        require(
            payValue > highestBidPriceValue,
            "bid price must greater than highestBidPrice"
        );

        //校验通过，修改拍卖信息:先修改状态再退钱(防止重入攻击)
        //设置highestBidderAddr、highestBidPriceAmount、highestBidPriceAmount
        address preHighestBidderAddr = nowAuction.highestBidderAddr;
        uint256 preHighestBidPriceAmount = nowAuction.highestBidPriceAmount;
        address preTokenAddress = nowAuction.tokenAddress;

        nowAuction.highestBidderAddr = msg.sender;

        //若是则把出价地址的amount枚_tokenAddress代币转移到当前合约
        if (_tokenAddress != address(0)) {
            //处理erc20资产支付
            nowAuction.highestBidPriceAmount = amount;
            nowAuction.tokenAddress = _tokenAddress;
            //从msg.sender地址转移amount枚_tokenAddress代币到当前合约address(this)
            IERC20(_tokenAddress).safeTransferFrom(
                msg.sender,
                address(this),
                amount
            );
        } else {
            //处理eth支付，假设msg.value单位是eth，则amount=msg.value=个
            require(msg.value > 0, "send ETH or specify token");
            //接收的eth必须大于等于msg.value
            require(msg.value >= amount, "ETH amount mismatch");
            nowAuction.highestBidPriceAmount = msg.value;
            nowAuction.tokenAddress = address(0);
        }

        //最后当前合约退回highestBidPriceAmount枚tokenAddress代币给前一个最高出价地址
        if (
            preHighestBidderAddr != address(0) && preHighestBidPriceAmount > 0
        ) {
            if (preTokenAddress != address(0)) {
                //退回erc20资产
                // 写法1不安全 ：IERC20(preTokenAddress).transfer(
                //     preHighestBidderAddr,
                //     preHighestBidPriceAmount
                // );
                // 建议写法2：
                IERC20(preTokenAddress).safeTransfer(
                    preHighestBidderAddr,
                    preHighestBidPriceAmount
                );
            } else {
                //退回eth
                // payable(preHighestBidderAddr).transfer(
                //     preHighestBidPriceAmount
                // );
                (bool success, ) = payable(preHighestBidderAddr).call{
                    value: preHighestBidPriceAmount
                }("");
                require(success, "ETH send failed");
            }
        }

        // require(
        //     msg.value > nowAuction.highestBidPriceAmount &&
        //         msg.value > nowAuction.startPrice,
        //     "bid price must greater than highestBidPrice and start price"
        // );
        // //校验通过，修改拍卖信息:先修改状态再退钱(防止重入攻击)
        // address preHighestBidderAddr = nowAuction.highestBidderAddr;
        // uint256 preHighestBidPrice = nowAuction.highestBidPriceAmount;
        // nowAuction.highestBidderAddr = msg.sender;
        // nowAuction.highestBidPriceAmount = msg.value;

        // if (
        //     preHighestBidderAddr != address(0) &&
        //     preHighestBidPrice > 0 &&
        //     address(this).balance >= preHighestBidPrice
        // ) {
        //     //退钱给前一个最高出价者
        //     payable(preHighestBidderAddr).transfer(preHighestBidPrice);
        // }
    }

    //结束拍卖
    function endAuction(uint256 _actionId) external {
        Auction storage nowAuction = auctions[_actionId];
        //校验：当前时间是否大于拍卖结束时间，调用者是否是拍卖拥有者，block.timestamp区块链时间单位是秒
        require(
            nowAuction.isEnd == false &&
                block.timestamp >
                nowAuction.startTime + nowAuction.durationTime,
            "Aution is not end!"
        );
        require(
            msg.sender == nowAuction.owner,
            "you are not the owner of this auction!"
        );
        //校验通过，结束拍卖
        nowAuction.isEnd = true;
        //转钱给nft拍卖拥有者：有人出价而且当前合约余额大于最高出价
        if (
            nowAuction.highestBidPriceAmount > 0 &&
            nowAuction.highestBidderAddr != address(0)
        ) {
            //转钱给nft拍卖拥有者
            if (nowAuction.tokenAddress != address(0)) {
                //转账erc20代币
                IERC20(nowAuction.tokenAddress).safeTransfer(
                    nowAuction.owner,
                    nowAuction.highestBidPriceAmount
                );
            } else {
                //转账eth
                (bool success, ) = payable(nowAuction.owner).call{
                    value: nowAuction.highestBidPriceAmount
                }("");
                require(success, "ETH send failed");
            }
            //把nft集合nftAddress中编号为nftId的nft,其拥有者转给最高出价者
            IERC721(nowAuction.nftAddress).safeTransferFrom(
                nowAuction.owner,
                nowAuction.highestBidderAddr,
                nowAuction.nftId
            );
        }
    }

    function getNowTime() external view returns (uint256) {
        return block.timestamp;
    }
}



```


nft集合的合约代码TestERC721.sol：
```
pragma solidity ^0.8;

import "@openzeppelin/contracts/token/ERC721/extensions/ERC721Enumerable.sol";
import "@openzeppelin/contracts/access/Ownable.sol";

contract TestERC721 is ERC721Enumerable, Ownable {
    uint256 public nextTokenId;

    constructor() ERC721("TestERC721", "TERC721") Ownable(msg.sender) {}

    function mint(address to, uint256 tokenId) external onlyOwner {
        //调用 _mint 会创建一个唯一的nft代币，将该nft代币的所有权分配给to地址，且编号为tokenId
        _mint(to, tokenId);
    }

    function _baseURI() internal pure override returns (string memory) {
        return "https://example.com/api/token/";
    }
}

```

测试：先部署TestERC721.sol，再执行01_deploy_nft_auction.js部署NftAuction.sol合约，最后用钱包测试账户2出价从而使账户2成为最高出价者，最后结束拍卖校验nft归属权是否属于账户2
