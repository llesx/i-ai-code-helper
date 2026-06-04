- hardhat是一个以太坊开发框架，使用hardhat包启动一个本地以太坊网络节点:
```
npx hardhat node，启动后默认在 http://127.0.0.1:8545 上监听
```
- Ignition 是一个智能合约部署管理系统，使用Hardhat Ignition部署智能合约到本地网络
```
##其中Lock.js文件中指定了需要部署的合约，部署智能合约到本地网络
npx hardhat ignition deploy ./ignition/modules/Lock.js  --network localhost  
##部署到sepolia网络
npx hardhat ignition deploy ./ignition/modules/Lock.js  --network sepolia 
##部署第一次后,第二次需强制重新部署才能改变合约地址
npx hardhat ignition deploy ./ignition/modules/Lock.js  --network sepolia --reset
```
- 使用dotenv代替全局变量
```
npm install dotenv 

```
- 使用hardhat测试

使用账户1部署两万枚TST代币，然后账户1转账一万枚给账户2，账户2转五枚给账户3，账户1再转五枚给账户3

TST.sol：
```
pragma solidity ^0.8;

import {ERC20} from "@openzeppelin/contracts/token/ERC20/ERC20.sol";
import {ERC20Permit} from  "@openzeppelin/contracts/token/ERC20/extensions/ERC20Permit.sol";

contract TST is ERC20,ERC20Permit{
    constructor(uint supply) ERC20("TST","TST") ERC20Permit("TST"){
        _mint(msg.sender,supply*10**decimals());
    }
}

```

TST.js
```
const hre=require("hardhat")
const {expect}=require("chai")

describe("TST TEST",function(){
    let account1,account2,account3
    let tstContract
    let supply=20000;//代币总供应量(个)
    let deci;//代币最小位数，18
    let totalSupply;//代币总供应量(最小单位)

    //开始每个it方法测试之前都先执行这个
    beforeEach(async function(){
        console.log("2s后开始测试...");
        await new Promise(resolve=>setTimeout(resolve,2000));
    })
    const {ethers}=hre;

    //部署合约到Hardhat内置的临时内存网络中，用完后合约和数据都会被销毁
    it("部署合约",async function(){
        //得到tst合约工厂
        let tstFactory=await ethers.getContractFactory("TST");
        //ethers.getSigners()默认的返回20个钱包测试账户，这里只取了三个
        [account1,account2,account3]=await ethers.getSigners();
        //Hardhat内置的临时内存网络会自动创建20个钱包测试账户，每个钱包账户有10000个ETH，部署合约时会默认使用第一个钱包账户进行部署
        console.log("合约部署者地址:",account1.address);
        //开始部署TST合约
        tstContract=await tstFactory.deploy(supply);
        tstContract.waitForDeployment();
        let tstContractAddr=await tstContract.getAddress();
        //部署成功后断言合约地址不为空
        expect(tstContractAddr).to.length.greaterThan(0);
        console.log("合约地址:",tstContractAddr);
        console.log("合约name:",await tstContract.name());
        console.log("合约symbol:",await tstContract.symbol());
        console.log("合约decimals:",await tstContract.decimals());//返回18n，n表示BigInt类型
        //代币最小位数，返回18n，n表示BigInt类型
        deci=await tstContract.decimals();
        //总供应量（最小单位）
        totalSupply=await tstContract.totalSupply();//返回 20000 * 10^18
        //总供应量（代币单位，个）
        const tstAmount=ethers.formatUnits(totalSupply,deci);//返回 20000，等价于totalSupply/(10^18)；而ethers.parseUnits("20000", deci)等价于 20000 * 10^18
        console.log("合约代币总供应量（最小单位）：",totalSupply);
        console.log("合约代币总供应量（代币单位，个）：",tstAmount);
        console.log(`钱包${account1.address}的TST余额(最小单位):`,await tstContract.balanceOf(account1.address));
        console.log(`钱包${account1.address}的TST余额(个):`,ethers.formatUnits(await tstContract.balanceOf(account1.address),deci));
    })
    
    it("转账",async function(){
        console.log("钱包1转一万枚代币给钱包2...");
        //直接用tstContract，默认用合于部署者account1转账给account2，转20000个TST的一半给account2，即一万个
        const tx=await tstContract.transfer(account2.address,totalSupply/2n); //totalSupply 是 BigInt 类型，注意 n 后缀，表示 BigInt
        //查询account2的余额
       await tstContract.balanceOf(account2.address).then(balance=>{
            console.log(`钱包2:${account2.address}的TST余额(最小单位):`,balance);
            console.log(`钱包2:${account2.address}的TST余额(个):`,ethers.formatUnits(balance,deci));//等价于balance/(10^18)
        })

        //account1转5个TST给account3
        console.log("钱包1转5枚代币给钱包3...")
        const tx2=await tstContract.transfer(account3.address,ethers.parseUnits("5",deci));//等价于 5 * (10^18)
        //console.log("account1给account3转账5个TST的交易信息:",tx2);
        //查询account3的余额
        await tstContract.balanceOf(account3.address).then(balance=>{
            console.log(`钱包3:${account3.address}的TST余额(最小单位):`,balance);
            console.log(`钱包3:${account3.address}的TST余额(个):`,ethers.formatUnits(balance,deci));
        });

        console.log("钱包2转5枚代币给钱包3...")
        const tx23=await tstContract.connect(account2).transfer(account3.address,ethers.parseUnits("5",deci));//等价于 5 * (10^18)
        //查询account3的余额
        await tstContract.balanceOf(account3.address).then(balance=>{
            console.log(`钱包3:${account3.address}的TST余额(最小单位):`,balance);
            console.log(`钱包3:${account3.address}的TST余额(个):`,ethers.formatUnits(balance,deci));
        });


        console.log("钱包1的TST余额（个）：",ethers.formatUnits(await tstContract.balanceOf(account1.address),deci))
        console.log("钱包2的TST余额（个）：",ethers.formatUnits(await tstContract.balanceOf(account2.address),deci))
        console.log("钱包3的TST余额（个）：",ethers.formatUnits(await tstContract.balanceOf(account3.address),deci))

    })
})
```
运行【npx hardhat test .\test\TST.js】得到：
![image](https://i-blog.csdnimg.cn/direct/be0438f1022d4a30b590a99c21376319.png)
