package com.asiainfo.aiagent.main;

import com.asiainfo.aiagent.main.spliter.MarkDownSplitter;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.ContentFormatter;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.ContentFormatTransformer;
import org.springframework.ai.transformer.KeywordMetadataEnricher;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
@RequiredArgsConstructor
@Slf4j
public class V2DocInitializer {


    private final VectorStore embeddingStore;

    @Value("${ai.agent.docPath}")
    private String docPath;

//    @Value("${ai.agent.maxSegmentSize}")
//    private Integer maxSegmentSize;

    @Value("classpath:alarm-knowledge.md")
    private Resource dealmethod;

//    @PostConstruct
    @SneakyThrows
    public void init(){
        TextReader textReader = new TextReader(dealmethod);
        textReader.getCustomMetadata().put("name",dealmethod.getFile().getName());

//        KeywordMetadataEnricher splitter = new KeywordMetadataEnricher(chatModel,500);

//        TokenTextSplitter splitter = new TokenTextSplitter(500,200,5,1000,true);

        MarkDownSplitter splitter = new MarkDownSplitter();

        List<Document> documents = splitter.apply(textReader.get());

        documents.forEach(document -> {
            document.getMetadata().put("title",document.getContent().split("\n")[0]);
        });
        // 使用默认的向量模型
        embeddingStore.add(documents);

        // todo

        log.info("加载文档: {}结束=============》", textReader.getCustomMetadata().get("name"));

        System.out.println(documents);
    }
}
