package com.asiainfo.aiagent.knowledge.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.knowledge.constants.DocMetaData;
import com.asiainfo.aiagent.knowledge.domain.BizDocument;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocSegBo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreSegQuestionBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocSegMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.document.Document;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.*;
import static org.springframework.ai.reader.TextReader.CHARSET_METADATA;
import static org.springframework.ai.vectorstore.MilvusVectorStore.DISTANCE_FIELD_NAME;

public class DocUtil {

    private static StoreDocSegMapper docSegMapper = SpringUtil.getBean(StoreDocSegMapper.class);


    public static List<StoreDocSegVo> documents2StoreDocSegVo(List<Document> documents) {
        return documents.stream().map(doc -> {
            StoreDocSegVo storeDocSegVo = new StoreDocSegVo();
            storeDocSegVo.setBlockId(doc.getId());
            storeDocSegVo.setContent(doc.getContent());
            storeDocSegVo.setTitle((String) doc.getMetadata().get(METADATA_TITLE));
            return storeDocSegVo;
        }).collect(Collectors.toList());
    }


    public static BizDocument segToBizDocuments(StoreSegQuestionBo segQuestionBo) {
        BizDocument bizDocument = new BizDocument();
        bizDocument.setDocId(segQuestionBo.getDocId());
        bizDocument.setDocType(SplitType.DEFAULT_QA.getDocType());
        bizDocument.setEnabled(EnableStatus.ENABLE.getCode());
        bizDocument.setQuestion(segQuestionBo.getQuestion());
        bizDocument.setQuestionId(segQuestionBo.getQuestionId());
        bizDocument.setOptType(segQuestionBo.getOptType());
        bizDocument.setKnowledgeId(segQuestionBo.getKnowledgeId());
        bizDocument.setId(segQuestionBo.getSegId());
        bizDocument.setTitle(segQuestionBo.getQuestion());
        bizDocument.setDocumentId(segQuestionBo.getId().toString());
        return bizDocument;
    }


    public static List<BizDocument> segQToBizDocuments(List<StoreSegQuestionBo> segQuestionBoList) {
        return segQuestionBoList.stream().map(segBo -> segToBizDocuments(segBo)).collect(Collectors.toList());
    }


    public static List<BizDocument> segToBizDocuments(List<StoreDocSegBo> segBoList) {
        return segBoList.stream().map(segBo ->
                {
                    BizDocument bizDocument = BeanUtil.toBean(segBo, BizDocument.class);
                    bizDocument.setDocumentId(segBo.getId().toString());
                    return bizDocument;
                }
        ).collect(Collectors.toList());

    }


    public static List<Document> storeDocSeg2Documents(List<BizDocument> bizDocuments) {

        Assert.notEmpty(bizDocuments, () -> "文档段不能为空");
        BizDocument bizDocument = bizDocuments.get(0);
        String docType = bizDocument.getDocType();


        if (SplitType.DEFAULT_QA.getDocType().equals(docType)) {
            return docSeg2QaDocuments(bizDocuments);
        }
        return docSeg2TextDocuments(bizDocuments);
    }


    private static List<Document> docSeg2TextDocuments(List<BizDocument> bizDocuments) {
        return bizDocuments.stream().map(bizDocument -> {

            Assert.hasText(bizDocument.getDocType(), () -> "类型不能为空");
            Assert.notNull(bizDocument.getKnowledgeId(), () -> "知识库id不能为空");
            Assert.notNull(bizDocument.getId(), () -> "文档id不能为空");

            Map<String, Object> metaData = buildMetaData(bizDocument);

            String content = bizDocument.getContent();

            return new Document(bizDocument.getId().toString(), content, metaData);
        }).collect(Collectors.toList());
    }

    @NotNull
    private static List<Document> docSeg2QaDocuments(List<BizDocument> bizDocuments) {
        return bizDocuments.stream().map(bizDocument -> {
            Assert.hasText(bizDocument.getDocType(), () -> "类型不能为空");
            Assert.notNull(bizDocument.getKnowledgeId(), () -> "知识库id不能为空");
            Assert.notNull(bizDocument.getDocumentId(), () -> "文档id不能为空");

            Map<String, Object> metaData = buildMetaData(bizDocument);

            metaData.put(METADATA_QUESTION_ID, bizDocument.getQuestionId());

            return new Document(bizDocument.getDocumentId(), Optional.ofNullable(bizDocument.getQuestion()).orElse(bizDocument.getTitle()), metaData);

        }).collect(Collectors.toList());
    }

    private static Map<String, Object> buildMetaData(BizDocument bizDocument) {

        Map<String, Object> customMetadata = getMetadata();

        customMetadata.put(METADATA_TYPE, bizDocument.getDocType());

        customMetadata.put(METADATA_TITLE, bizDocument.getTitle());

        if (bizDocument.getDocId()!=null) {
            customMetadata.put(METADATA_PARENT_DOC_ID, bizDocument.getDocId().toString());
        }

        customMetadata.put(METADATA_SEGMENT_ID, bizDocument.getId().toString());

        customMetadata.put(METADATA_KNOWLEDGE_ID, bizDocument.getKnowledgeId().toString());

        customMetadata.put(METADATA_DOC_NAME, bizDocument.getTitle());

        customMetadata.put(METADATA_ENABLE, Optional.ofNullable(bizDocument.getEnabled()).orElse(EnableStatus.ENABLE.getCode()));

        return customMetadata;
    }


    @NotNull
    private static Map<String, Object> getMetadata() {
        Map<String, Object> customMetadata = new HashMap<>();

        customMetadata.put(CHARSET_METADATA, StandardCharsets.UTF_8);

        customMetadata.put(METADATA_TIME, new Date());

        return customMetadata;
    }

    public static Document createDocument(String content) {
        return new Document(content, getMetadata());
    }



    public static List<Document> distinct(List<Document> documents) {
        return  CollUtil.distinct(documents, doc -> (String) doc.getMetadata().get(DocMetaData.METADATA_SEGMENT_ID), false);
    }

    public static String getDocumentText(List<Document> documents) {
        if (CollectionUtils.isEmpty(documents)){
            return "";
        }
        return toBizDocuments(documents).stream().map(BizDocument::getContent).collect(Collectors.joining(System.lineSeparator()));
    }

    public static List<BizDocument> toBizDocuments(List<Document> documents) {
        Map<Long, Float> scoreMap = documents.stream()
                .collect(Collectors.toMap(K -> Long.valueOf((String) K.getMetadata().get(METADATA_SEGMENT_ID)), v -> (Float) v.getMetadata().get(DISTANCE_FIELD_NAME),(v1, v2) ->
                    v1 > v2 ? v1 : v2
                ));

        List<StoreDocSegVo> storeDocSegVos = docSegMapper.selectVoBatchIds(scoreMap.keySet());

        return storeDocSegVos.stream().map(item->{
            BigDecimal decimal = BigDecimal.valueOf((1 -  scoreMap.get(item.getId())));
            item.setSimilarity(decimal.setScale(2, RoundingMode.HALF_UP).doubleValue());
            return item;
        }).sorted(Comparator.comparing(StoreDocSegVo::getSimilarity).reversed())
                .map(doc->BeanUtil.toBean(doc, BizDocument.class)).collect(Collectors.toList());
    }
}
