一个nft拍卖合约，该合约可以同时拍卖多个nft，每个nft的拥有者不一样，每个nft拍卖都有截止时间，每次拍卖时出价者比上一个出价者高则拍卖成功，等到拍卖结束后会把nft拥有者的nft转给最高出价者，同时把eth转给拥有者：
```
pragma solidity ^0.8.0;

//定义标准的 NFT 合约应具备的一组函数，接口定义的函数出入参与底层函数出入参一致即可不用显式实现该接口函数，调用时编译器会正常处理底层函数调用，底层调用依旧匹配 safeTransferFrom 的选择器
interface IERC721 {
    function safeTransferFrom(
        address from,
        address to,
        uint256 tokenId
    ) external;
}

contract NftAuction {
    struct Auction {
        address owner; //nft拍卖拥有者
        uint256 startTime; //拍卖开始时间
        uint256 durationTime; //拍卖持续时间
        uint256 startPrice; //拍卖最小起始价
        bool isEnd; //拍卖是否结束，冗余字段
        address highestBidderAddr; //最高出价者
        uint256 highestBidPrice; //最高出价
        address nftAddress; //nft合约地址
        uint256 nftId; //nft的id
    }
    mapping(uint256 => Auction) public auctions; //所有的拍卖信息
    uint256 public nextActionId; //下一个拍卖的id
    address public adimin; //管理员
    constructor() {
        adimin = msg.sender;
    }

    //创建一个拍卖
    function createAuction(
        uint256 _durationTime,
        uint256 _startPrice,
        address _nftAddress,
        uint256 _nftId
    ) external {
        //校验
        require(_durationTime > 0, "Invalid duration");
        require(_startPrice > 0, "Invalid start price");
        //校验通过，保存一个新的拍卖信息
        auctions[nextActionId] = Auction({
            owner: msg.sender,
            startTime: block.timestamp,
            durationTime: _durationTime,
            startPrice: _startPrice, //拍卖最小起始价
            isEnd: false,
            highestBidderAddr: address(0), //初始地址0x000
            highestBidPrice: 0, //最高价初始价格0
            nftAddress: _nftAddress,
            nftId: _nftId
        });
        nextActionId++;
    }

    //参与拍卖
    function bid(uint256 _actionId) external payable {
        Auction storage nowAuction = auctions[_actionId];
        //校验:拍卖是否结束，拍卖价格是否大于前一个人
        require(
            nowAuction.isEnd == false &&
                block.timestamp <
                nowAuction.startTime + nowAuction.durationTime,
            "Aution is end!"
        );
        require(
            msg.value > nowAuction.highestBidPrice &&
                msg.value > nowAuction.startPrice,
            "bid price must greater than highestBidPrice and start price"
        );
        //校验通过，修改拍卖信息:先修改状态再退钱(防止重入攻击)
        address preHighestBidderAddr = nowAuction.highestBidderAddr;
        uint256 preHighestBidPrice = nowAuction.highestBidPrice;
        nowAuction.highestBidderAddr = msg.sender;
        nowAuction.highestBidPrice = msg.value;

        if (
            preHighestBidderAddr != address(0) &&
            preHighestBidPrice > 0 &&
            address(this).balance >= preHighestBidPrice
        ) {
            //退钱给前一个最高出价者
            payable(preHighestBidderAddr).transfer(preHighestBidPrice);
        }
    }

    //结束拍卖
    function endAuction(uint256 _actionId) external {
        Auction storage nowAuction = auctions[_actionId];
        //校验：当前时间是否大于拍卖结束时间，调用者是否是拍卖拥有者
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
            nowAuction.highestBidPrice > 0 &&
            nowAuction.highestBidderAddr != address(0) &&
            address(this).balance >= nowAuction.highestBidPrice
        ) {
            payable(nowAuction.highestBidderAddr).transfer(
                nowAuction.highestBidPrice
            );
            //把nft打给最高出价者
            IERC721(nowAuction.nftAddress).safeTransferFrom(
                address(this),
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
