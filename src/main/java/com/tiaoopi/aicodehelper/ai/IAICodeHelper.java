package com.tiaoopi.aicodehelper.ai;


import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author liaozhifei@xinbaokeji.cn
 * @Date 2026/5/16
 * @Decription
 * @Since 1.0
 */
@Service
@Slf4j
public class IAICodeHelper {
    @Autowired
    private ChatModel qwenChatModel;

    private final static String systemMsg= """
            你是一个ai编程导航助手，请帮助用于仅回答关于编程方面的知识。
            """ ;

    public String chat(String question) {
        UserMessage userMessage=UserMessage.from(question);
        SystemMessage systemMessage=SystemMessage.from(systemMsg);
        ChatResponse chatResponse=qwenChatModel.chat(systemMessage,userMessage);
        AiMessage aiMessage=chatResponse.aiMessage();
        log.info("\n问：{}\n千问答：{}",question,aiMessage.toString());
        return aiMessage.text();
    }

    /**
     * 多模态：读取图片
     * @param userMessage
     * @return
     */
    public String chatWithImage(UserMessage userMessage) {
        ChatResponse chatResponse=qwenChatModel.chat(userMessage);
        AiMessage aiMessage=chatResponse.aiMessage();
        log.info("\n问：{}\n千问答：{}",userMessage.contents().get(0).toString(),aiMessage.toString());
        return aiMessage.text();
    }
}
