package com.er.aicodehelper.helper;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author liaozhifei@xinbaokeji.cn
 * @Date 2026/5/24
 * @Decription
 * @Since 1.0
 */

@Configuration
public class IAiCodeHelperServiceFactory {
    @Autowired
    private ChatModel qwenChatModel;

    /**
     * 普通的IAiCodeHelperService，不增加内存会话记忆
     * @return
     */
    //@Bean
    public IAiCodeHelperService getIAiCodeHelperService(){
        return AiServices.create(IAiCodeHelperService.class,qwenChatModel);
    }

    /**
     * 增加内存会话记忆的IAiCodeHelperService
     * @return
     */
    @Bean
    public IAiCodeHelperService getIAiCodeHelperServiceWithMemory(){
        //增加内存会话记忆
        ChatMemory chatMemory= MessageWindowChatMemory.withMaxMessages(5);
        return AiServices.builder(IAiCodeHelperService.class)
                .chatModel(qwenChatModel)
                .chatMemory(chatMemory).build();
    }
}
