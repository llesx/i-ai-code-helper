package com.tiaoopi.aicodehelper.ai;

import com.tiaoopi.aicodehelper.ai.tools.IAiLearnTool;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
//    @Autowired
//    private ChatModel qwenChatModel;
    @Autowired
    @Qualifier("myQwenChatModel")
    private ChatModel myQwenChatModel;
    @Autowired
    private ContentRetriever contentRetriever;
    @Autowired
    private McpToolProvider mcpToolProvider;
    @Autowired
    private StreamingChatModel streamingChatModel;

    /**
     * 普通的IAiCodeHelperService，不增加内存会话记忆
     * @return
     */
    //@Bean
    public IAiCodeHelperService getIAiCodeHelperService(){
        return AiServices.create(IAiCodeHelperService.class,myQwenChatModel);
    }

    /**
     * 增加内存会话记忆的IAiCodeHelperService
     * @return
     */
    @Bean
    public IAiCodeHelperService getIAiCodeHelperServiceWithMemory(){
        //增加内存会话记忆（最多保留3条消息）
        ChatMemory chatMemory= MessageWindowChatMemory.withMaxMessages(4);
        return AiServices.builder(IAiCodeHelperService.class)
                .chatModel(myQwenChatModel)
                .streamingChatModel(streamingChatModel)
                .chatMemory(chatMemory)
                .chatMemoryProvider(memoryId->MessageWindowChatMemory.withMaxMessages(40))
                .contentRetriever(contentRetriever) //自定义RAG检索器:检索目录/resources/docs下的所有md文件
                .tools(new IAiLearnTool()) //自定义爬虫工具:搜索编程导航上的编程课程
                .toolProvider(mcpToolProvider)
                .build();
    }
}
