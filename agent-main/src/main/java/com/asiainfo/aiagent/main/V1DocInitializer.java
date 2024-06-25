package com.asiainfo.aiagent.main;

import cn.hutool.core.io.FileUtil;
import com.asiainfo.aiagent.main.spliter.MDSplitter;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.dashscope.QwenTokenizer;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static dev.langchain4j.data.document.loader.FileSystemDocumentLoader.loadDocuments;

@Component
@RequiredArgsConstructor
@Slf4j
public class V1DocInitializer {

    private final EmbeddingModel embeddingModel;

    private final EmbeddingStore embeddingStore;

    @Value("${ai.agent.docPath}")
    private String docPath;

    @Value("${ai.agent.maxSegmentSize}")
    private Integer maxSegmentSize;

    @Value("${ai.qwen.apiKey}")
    private String qwenKey;

    @PostConstruct
    public void init(){

        log.info("正在加载文档=============》");
        List<Document> documents = loadDocuments(Paths.get(docPath), new TextDocumentParser());


        for (Document document : documents) {
//            DocumentSplitter splitter = DocumentSplitters.recursive(
//                    maxSegmentSize,
//                    0);

            MDSplitter splitter = new MDSplitter(maxSegmentSize, 0);


            List<TextSegment> segments = splitter.split(document);

            ArrayList<TextSegment> list = new ArrayList<>();
            for (TextSegment segment : segments) {
                list.add(segment);
                if (list.size()>20){
                    List<Embedding> embeddings = embeddingModel.embedAll(list).content();
                    embeddingStore.addAll(embeddings, list);
                    list.clear();
                }
            }

            List<Embedding> embeddings = embeddingModel.embedAll(list).content();
            embeddingStore.addAll(embeddings, list);
        }


        List<String> fileList = Arrays.stream(FileUtil.ls(docPath)).map(File::getName).collect(Collectors.toList());


        log.info("加载到文档: {}=============》", fileList);
    }
}
