package com.asiainfo.aiagent.main;

import cn.hutool.core.io.FileUtil;
import com.asiainfo.aiagent.knowledge.spliter.QaDefaultSplitter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.ai.reader.TextReader.CHARSET_METADATA;

@SpringBootTest
@Slf4j
@ActiveProfiles("local")
public class StoreTest {

    @Autowired
    private VectorStore embeddingStore;


    @Value("${ai.agent.docPath}")
    private String docPath;

//    @Value("${ai.agent.maxSegmentSize}")
//    private Integer maxSegmentSize;

    private Resource dealmethod;


    @Test
    public void testMilvus(){
        embeddingStore.add(List.of(new Document("测试Milvus查询", Map.of(CHARSET_METADATA, "UTF-8"))));


    }

    @Test
    public void testTongyi(){
        List<Document> documents = embeddingStore.similaritySearch(SearchRequest.query("Milvus"));

        System.out.println(documents);
    }

    @Test
    @SneakyThrows
    public void test(){
        File[] files = FileUtil.ls(docPath);
        for (File file : files) {
            if (file.isDirectory()) {
                continue;
            }
            TextReader textReader = new TextReader(new FileSystemResource(file));
            textReader.getCustomMetadata().put("name",file.getName());

//        KeywordMetadataEnricher splitter = new KeywordMetadataEnricher(chatModel,500);

//        TokenTextSplitter splitter = new TokenTextSplitter(500,200,5,1000,true);

            QaDefaultSplitter splitter = new QaDefaultSplitter();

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

    private void handleVector(List<Document> documents) {
        documents.forEach(item->{

            Boolean isZeroVector =  isZeroVector(item.getEmbedding());

            if (isZeroVector){
                System.out.println("isZeroVector: "+item.getContent());
                item.setEmbedding(convertZeroVector(item.getEmbedding()));
            }


        });
    }

    private List<Double> convertZeroVector(List<Double> embedding) {

        return embedding.stream().map(e->{
            if (e.doubleValue()==0){
                return Double.valueOf(0.0000000000000001);
            }
            return e;
        }).collect(Collectors.toList());

    }

    private Boolean isZeroVector(List<Double> embedding) {
        for (Double e : embedding) {
            if (e.doubleValue()==0){
                return true;
            }
        }
        return false;
    }

}
