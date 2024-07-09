package com.asiainfo.aiagent.knowledge.utils;

import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocBo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocSegBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.document.Document;
import org.springframework.util.Assert;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.*;
import static org.springframework.ai.reader.TextReader.CHARSET_METADATA;

public class DocUtil {


    public static List<StoreDocSegVo> documents2StoreDocSegVo(List<Document> documents) {
        return documents.stream().map(doc->{
            StoreDocSegVo storeDocSegVo = new StoreDocSegVo();
            storeDocSegVo.setBlockId(doc.getId());
            storeDocSegVo.setContent(doc.getContent());
            storeDocSegVo.setTitle((String) doc.getMetadata().get(METADATA_TITLE));
            return storeDocSegVo;
        }).collect(Collectors.toList());
    }

    public static List<Document> storeDocSeg2Documents(List<StoreDocSegBo> segBoList) {

        Assert.notEmpty(segBoList,() ->  "文档段不能为空");
        String docType = segBoList.get(0).getDocType();


        if(SplitType.DEFAULT_QA.getKey().equals(docType)){
            return docSeg2QaDocuments(segBoList);
        }
        return  docSeg2TextDocuments(segBoList);
    }


    private static List<Document> docSeg2TextDocuments(List<StoreDocSegBo> segBoList) {
        return segBoList.stream().map(storeDocSegVo -> {

            Assert.hasText(storeDocSegVo.getDocType(),() ->  "类型不能为空");
            Assert.notNull(storeDocSegVo.getKnowledgeId(),() ->  "知识库id不能为空");
            Assert.notNull(storeDocSegVo.getId(),() ->  "文档id不能为空");

            Map<String, Object> metaData = buildMetaData(storeDocSegVo);

            String content = storeDocSegVo.getContent();

            return new Document(storeDocSegVo.getBlockId(), content, metaData);
        }).collect(Collectors.toList());
    }

    @NotNull
    private static List<Document> docSeg2QaDocuments(List<StoreDocSegBo> segBoList) {
        return segBoList.stream().map(storeDocSegVo -> {
            Assert.hasText(storeDocSegVo.getDocType(),() ->  "类型不能为空");
            Assert.notNull(storeDocSegVo.getKnowledgeId(),() ->  "知识库id不能为空");
            Assert.notNull(storeDocSegVo.getDocId(),() ->  "文档id不能为空");
            Map<String, Object> metaData = buildMetaData(storeDocSegVo);

            String content = storeDocSegVo.getContent();

            metaData.put(METADATA_CONTENT, content);

            return new Document(storeDocSegVo.getBlockId(), storeDocSegVo.getTitle(), metaData);

        }).collect(Collectors.toList());
    }

    private static Map<String, Object> buildMetaData(StoreDocSegBo bo) {
        Assert.notNull(bo.getBlockId(), () -> "块id不能为空");

        Map<String, Object> customMetadata = getMetadata();

        customMetadata.put(METADATA_TYPE, bo.getDocType());

        customMetadata.put(METADATA_TITLE, bo.getTitle());

        customMetadata.put(METADATA_PARENT_DOC_ID, bo.getDocId());

        customMetadata.put(METADATA_KNOWLEDGE_ID, bo.getKnowledgeId());

        customMetadata.put(METADATA_DOC_NAME, bo.getTitle());

        return customMetadata;
    }


    @NotNull
    private static Map<String, Object> getMetadata() {
        Map<String, Object> customMetadata = new HashMap<>();

        customMetadata.put(CHARSET_METADATA, StandardCharsets.UTF_8);

        customMetadata.put(METADATA_TIME,new Date());

        return customMetadata;
    }

    public static Document createDocument(String content) {
        return new Document(content, getMetadata());
    }
}
