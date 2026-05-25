package com.er.aicodehelper.helper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class IAiCodeHelperServiceTest {
    @Autowired
    IAiCodeHelperService iAiCodeHelperService;

    @Test
    void chat() {
        String result=iAiCodeHelperService.chat("今天是疯狂星期四");
        System.out.println(result);

        String result2=iAiCodeHelperService.chat("我刚刚说今天是周几？");
        System.out.println(result2);
    }

}