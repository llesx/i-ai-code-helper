package com.tiaoopi.aicodehelper.ai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class IAiCodeHelperServiceTest {
    @Autowired
    IAiCodeHelperService iAiCodeHelperService;

    @Test
    void chat() {
        String result=iAiCodeHelperService.chat("今天是星期三");
        System.out.println(result);

        String result2=iAiCodeHelperService.chat("我刚刚说今天是周几？");
        System.out.println(result2);

        String result3=iAiCodeHelperService.chat("今天天气不错");
        System.out.println(result3);

        String result4=iAiCodeHelperService.chat("今天适合出行");
        System.out.println(result4);

        String result5=iAiCodeHelperService.chat("我刚刚说今天是周几？");
        System.out.println(result5);
    }

    @Test
    void chatSuggest() {
        IAiCodeHelperService.Suggest suggest=iAiCodeHelperService.chatSuggest("我是旅行者1号，今天适合出行，有什么建议");
        System.out.println(suggest);
    }

    @Test
    void chatWithRag(){
        String result=iAiCodeHelperService.chat("我想学习golang智能合约，有那些golang基础？");
        System.out.println(result);
    }

    @Test
    void chatWithTool(){
        String result=iAiCodeHelperService.chat("我想搜索学习'ai课程'，有哪些？");
        System.out.println(result);
    }

    @Test
    void chatWithToolProvider(){
        String result=iAiCodeHelperService.chat("市面上有哪些主流的ai学习课程？");
        System.out.println(result);
    }

    @Test
    void chatWithGuardRail(){
        String result=iAiCodeHelperService.chat("我想搜索学习和password相关的课程，有哪些？");
        System.out.println(result);
    }

    @Test
    void chatWithListener(){
        String result=iAiCodeHelperService.chat("我想搜索学习和ai相关的课程，有哪些？");
        System.out.println(result);
    }

}