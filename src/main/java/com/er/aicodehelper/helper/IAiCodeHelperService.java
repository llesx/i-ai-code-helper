package com.er.aicodehelper.helper;

import dev.langchain4j.service.SystemMessage;

/**
 * @author liaozhifei@xinbaokeji.cn
 * @version 1.0
 * @date 2026/5/24
 * @description
 **/
public interface IAiCodeHelperService {

    @SystemMessage(fromResource = "system-promt.txt")
    String chat(String question);

}
