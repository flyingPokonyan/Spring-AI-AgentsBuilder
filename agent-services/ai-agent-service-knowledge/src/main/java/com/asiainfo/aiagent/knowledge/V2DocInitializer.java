package com.asiainfo.aiagent.knowledge;

import cn.hutool.core.io.FileUtil;
import com.asiainfo.aiagent.knowledge.spliter.MarkDownSplitter;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
@Slf4j
public class V2DocInitializer {


    private final VectorStore embeddingStore;

    @Value("${ai.agent.docPath}")
    private String docPath;

//    @Value("${ai.agent.maxSegmentSize}")
//    private Integer maxSegmentSize;
//
//    @Value("classpath:alarm-knowledge.md")
//    private Resource dealmethod;

//    @PostConstruct
    @SneakyThrows
    public void init(){
        File[] files = FileUtil.ls(docPath);
        for (File file : files) {
            if (file.isDirectory()) {
                continue;
            }
            TextReader textReader = new TextReader(new FileSystemResource(file));
            textReader.getCustomMetadata().put("name",file.getName());

//        KeywordMetadataEnricher splitter = new KeywordMetadataEnricher(chatModel,500);

//        TokenTextSplitter splitter = new TokenTextSplitter(500,200,5,1000,true);

            MarkDownSplitter splitter = new MarkDownSplitter();

            List<Document> documents =  splitter.apply(textReader.get())
                    .stream().map(doc -> {
                        String content = doc.getContent();
                        String title = getTitle(content);
                        doc.getMetadata().put("data",content);
                        return new Document(title,doc.getMetadata());

                    }).collect(Collectors.toList());


            // 使用默认的向量模型
            embeddingStore.add(documents);

            // todo

            log.info("加载文档: {}结束=============》", textReader.getCustomMetadata().get("name"));

            for (Document document : documents) {
                System.out.println(document.getContent());
            }
        }


    }

    private String getTitle(String content) {
        for (String s : content.split("\n")) {
            if (s.startsWith("## ")){
                return s;
            }
        }

        return null;
    }
}
