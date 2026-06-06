package com.er.aicodehelper.ai.model;

import com.er.aicodehelper.ai.listener.IAiListenerConfig;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @Author liaozhifei@xinbaokeji.cn
 * @Date 2026/6/6
 * @Decription
 * @Since 1.0
 */
@Configuration
@ConfigurationProperties("langchain4j.community.dashscope.chat-model")
@Data
public class IAiChatModel {

    private String modelName;

    private String apiKey;

    @Autowired
    private ChatModelListener chatModelListener;

    @Bean("myQwenChatModel")
    public ChatModel getQwenChatModel() {
        return QwenChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .listeners(List.of(chatModelListener))
                .build();
    }


}
