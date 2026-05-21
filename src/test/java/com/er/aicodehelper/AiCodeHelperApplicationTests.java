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

}
