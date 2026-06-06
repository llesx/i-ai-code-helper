package com.er.aicodehelper.ai;

import com.er.aicodehelper.ai.guardrail.IAiGuardRailConfig;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;

import java.util.List;

/**
 * @author liaozhifei@xinbaokeji.cn
 * @version 1.0
 * @date 2026/5/24
 * @description
 **/
@InputGuardrails({IAiGuardRailConfig.class})
public interface IAiCodeHelperService {

    @SystemMessage(fromResource = "system-promt.txt")
    String chat(String question);

    @SystemMessage(fromResource = "system-promt.txt")
    Suggest chatSuggest(String question);

    record Suggest(String name, List<String> contents) {};

}
