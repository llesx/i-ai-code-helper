package com.tiaoopi.aicodehelper;

import com.tiaoopi.aicodehelper.ai.IAICodeHelper;
import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AiCodeHelperApplicationTests {
    @Autowired
    private IAICodeHelper aiService;

    @Test
    void chatTest() {
        aiService.chat("你好，javaer学习ai开发，有什么课程推荐？");
    }

    /**
     * 多模态：读取图片
     */
    @Test
    public void chatWithImage() {
        UserMessage userMessage = UserMessage.from(
                TextContent.from("帮我分析这个图片"),
                ImageContent.from("https://i-operation.csdnimg.cn/ad/ad_pic/6d5ea1999acb4820b270a5966898b87f.jpeg"));
        aiService.chatWithImage(userMessage);
    }

    @Test
    void chatTestSystemMsg() {
        //设置了系统消息之后，ai只能回答该系统消息领域内的知识
        aiService.chat("计算地月距离");
    }

}
