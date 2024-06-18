package com.asiainfo.aiagent;

import cn.hutool.core.io.FileUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.ElasticsearchVectorStore;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
@Slf4j
public class DocInitializer {

    private final ZhiPuAiEmbeddingModel embeddingModel;

    private final ElasticsearchVectorStore embeddingStore;

    @Value("${ai.agent.docPath}")
    private String docPath;

    @Value("${ai.agent.maxSegmentSize}")
    private Integer maxSegmentSize;

    @PostConstruct
    public void init(){

        TextReader textReader = new TextReader(docPath);

        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter();

        List<Document> documents = tokenTextSplitter.split(textReader.get());
        // 使用默认的向量模型
        embeddingStore.add(documents);

        List<String> fileList = Arrays.stream(FileUtil.ls(docPath)).map(File::getName).collect(Collectors.toList());

        log.info("加载文档: {}结束=============》", fileList);
    }
}
