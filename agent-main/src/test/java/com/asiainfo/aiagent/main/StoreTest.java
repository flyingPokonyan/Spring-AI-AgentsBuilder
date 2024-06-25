package com.asiainfo.aiagent.main;

import com.asiainfo.aiagent.main.spliter.MarkDownSplitter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;

import java.util.List;

@SpringBootTest
public class StoreTest {

    @Autowired
    private VectorStore embeddingStore;

    @Value("${ai.agent.docPath}")
    private String docPath;

//    @Value("${ai.agent.maxSegmentSize}")
//    private Integer maxSegmentSize;

    @Value("classpath:alarm-knowledge.md")
    private Resource dealmethod;

    @Test
    @SneakyThrows
    public void test(){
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

        System.out.println(documents);
    }

}
