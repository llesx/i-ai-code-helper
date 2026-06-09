package com.er.aicodehelper.ai.controller;


import com.er.aicodehelper.ai.IAiCodeHelperService;
import dev.langchain4j.Internal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;


/**
 * @Author liaozhifei
 * @Date 2026/6/6
 * @Decription
 * @Since 1.0
 */
@Slf4j
@RestController
@RequestMapping("/iai")
public class IAiCharController {
    @Autowired
    private IAiCodeHelperService iaiCodeHelperService;

    @GetMapping("/chatWithStream")
    public Flux<ServerSentEvent<String>> chatWithStream(Integer memoryId,String question) {
        Flux<String> flux= iaiCodeHelperService.chatStream(memoryId,question);
        log.info("memoryId:{},question:{}",memoryId,question);
        return flux.map(chunk->ServerSentEvent.<String>builder().data(chunk).build());
    }

}
