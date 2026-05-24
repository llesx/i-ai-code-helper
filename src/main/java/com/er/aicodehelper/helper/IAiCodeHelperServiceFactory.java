package com.er.aicodehelper.helper;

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

    @Bean
    public IAiCodeHelperService getIAiCodeHelperService(){
        return AiServices.create(IAiCodeHelperService.class,qwenChatModel);
    }
}
