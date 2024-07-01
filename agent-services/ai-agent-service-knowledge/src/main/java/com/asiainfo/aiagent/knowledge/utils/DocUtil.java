package com.asiainfo.aiagent.knowledge.utils;

import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocSegBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.document.Document;
import org.springframework.util.Assert;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon.METADATA_PARENT_DOC_ID;
import static com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon.METADATA_TITLE;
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

    public static List<Document> storeDocSeg2Documents(List<StoreDocSeg> storeDocSegs,Long docId) {

        return storeDocSegs.stream().map(storeDocSegVo->{

            Assert.notNull(storeDocSegVo.getBlockId(),() ->  "块id不能为空");

            String content = storeDocSegVo.getContent();

            Map<String, Object> customMetadata = getMetadata();

            Document document = new Document(storeDocSegVo.getBlockId(),storeDocSegVo.getTitle(), customMetadata);

            document.getMetadata().put(METADATA_TITLE, content);

            document.getMetadata().put(METADATA_PARENT_DOC_ID, docId);

            return document;

        }).collect(Collectors.toList());
    }

    @NotNull
    private static Map<String, Object> getMetadata() {
        Map<String, Object> customMetadata = new HashMap<>();

        customMetadata.put(CHARSET_METADATA, StandardCharsets.UTF_8);

        return customMetadata;
    }

    public static Document createDocument(String content) {
        return new Document(content, getMetadata());
    }
}
