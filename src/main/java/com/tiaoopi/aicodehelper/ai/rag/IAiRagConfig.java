package com.tiaoopi.aicodehelper.ai.rag;


import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @Author liaozhifei
 * @Date 2026/5/30
 * @Decription 检索增强生成配置
 * @Since 1.0
 */
@Configuration
public class IAiRagConfig {
    @Autowired
    private EmbeddingModel embeddingModel;
    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore;
    @Value("${rag.docs.path:src/main/resources/docs/}")
    private String documentPath;

    @Bean
    public ContentRetriever iContentRetriever(){
        //加载文档
        List<Document> documents = FileSystemDocumentLoader.loadDocuments(documentPath);

        //切割文档:将文内容切割成多个段落,每个段落500个字符，段落之间允许重叠100个字符
        DocumentByParagraphSplitter documentByParagraphSplitter=new DocumentByParagraphSplitter(500,100);

        //文档加载器:将文档加载到内存中并保存到向量数据库中
        EmbeddingStoreIngestor ingestor= EmbeddingStoreIngestor.builder()
                //加载文档切割
                .documentSplitter(documentByParagraphSplitter)
                // 加载文档元信息
                .textSegmentTransformer(textSegment-> TextSegment.from(textSegment.metadata().getString("file_name")+"\n"+textSegment.text(),textSegment.metadata()))
                // 加载向量内存
                .embeddingStore(embeddingStore)
                // 加载向量模型
                .embeddingModel(embeddingModel)
                .build();
        //加载文档
        ingestor.ingest(documents);
        //内容加载器
        EmbeddingStoreContentRetriever contentRetriever= EmbeddingStoreContentRetriever.builder()
                //向量内存
                .embeddingStore(embeddingStore)
                //向量模型
                .embeddingModel(embeddingModel)
                //结果条数
                .maxResults(10)
                //相似度
                .minScore(0.8)
                .build();
        return  contentRetriever;
    }
}
