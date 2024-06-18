package com.asiainfo.aiagent;

import cn.hutool.core.io.FileUtil;

import cn.hutool.json.JSON;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.ContentFormatter;
import org.springframework.ai.document.DefaultContentFormatter;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.ContentFormatTransformer;
import org.springframework.ai.transformer.KeywordMetadataEnricher;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
@Slf4j
public class DocInitializer {

    private final ZhiPuAiChatModel chatModel;

    private final ZhiPuAiEmbeddingModel embeddingModel;

    private final VectorStore embeddingStore;

    @Value("${ai.agent.docPath}")
    private String docPath;

//    @Value("${ai.agent.maxSegmentSize}")
//    private Integer maxSegmentSize;

    @Value("classpath:dealmethod.md")
    private Resource dealmethod;

    @PostConstruct
    @SneakyThrows
    public void init(){
        TextReader textReader = new TextReader(dealmethod);
        textReader.getCustomMetadata().put("name",dealmethod.getFile().getName());

//        KeywordMetadataEnricher splitter = new KeywordMetadataEnricher(chatModel,500);

        TokenTextSplitter splitter = new TokenTextSplitter(500,500,5,1000,true);

        List<Document> documents = splitter.apply(textReader.get());
        // 使用默认的向量模型
        embeddingStore.add(documents);

        log.info("加载文档: {}结束=============》", textReader.getCustomMetadata().get("name"));

        System.out.println(documents);
    }
}
