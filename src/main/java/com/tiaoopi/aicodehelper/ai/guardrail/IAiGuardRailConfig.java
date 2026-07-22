package com.tiaoopi.aicodehelper.ai.guardrail;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;

import java.util.Arrays;
import java.util.List;

/**
 * @Author liaozhifei@xinbaokeji.cn
 * @Date 2026/6/5
 * @Decription
 * @Since 1.0
 */
public class IAiGuardRailConfig implements InputGuardrail {
    private static final List<String> iterms= Arrays.asList("pwd","password");

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        String content=userMessage.singleText().toLowerCase();
        //根据非单词字符分割字符串，得到单词数组（该数组全是单词，非单词会被丢弃）
        String[] words=content.split("\\W+");
        for(String word:words){
            if(iterms.contains(word)){
                return fatal("password is in the message");
            }
        }
        return success();
    }
}
