package com.er.aicodehelper;

import com.er.aicodehelper.helper.AIService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AiCodeHelperApplicationTests {
    @Autowired
    private AIService aiService;

    @Test
    void chatTest() {
        aiService.chat("你好，javaer学习ai开发，有什么课程推荐？");
    }

    @Test
    void chatTestSystemMsg() {
        //设置了系统消息之后，ai只能回答该系统消息领域内的知识
        aiService.chat("计算地月距离");
    }

}
