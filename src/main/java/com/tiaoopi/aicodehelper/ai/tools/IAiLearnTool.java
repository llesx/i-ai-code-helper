package com.tiaoopi.aicodehelper.ai.tools;

import com.google.common.collect.Lists;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @Author liaozhifei
 * @Date 2026/6/2
 * @Decription 自定义爬虫工具:搜索编程导航上的编程课程
 * @Since 1.0
 */
@Slf4j
public class IAiLearnTool {

    @Tool(name="learnTool",value = """
            Search programming courses on www.codefather.cn by keywords. 
            Quickly find targeted learning paths for developers, 
            from beginner to advanced, covering languages, 
            frameworks, and algorithms.
            """)
    public List<String> learnTool(@P(value="search for keyword")String keyword) throws IOException {
        keyword= URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        String url="https://www.codefather.cn/search/course?searchText="+keyword;

        Document html= Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .timeout(10000)
                .get();
        List<String> iterms= Lists.newArrayList();
        html.select(".text-lg").forEach(e->{
            iterms.add(e.text().trim());
        });
        return iterms;
    }

}
