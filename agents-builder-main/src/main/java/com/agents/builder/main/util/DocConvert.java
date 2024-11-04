package com.agents.builder.main.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.agents.builder.main.constants.DocMetaData;
import com.agents.builder.main.domain.EmbedDocument;
import org.springframework.ai.document.Document;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

import static com.agents.builder.main.constants.DocMetaData.*;
import static org.springframework.ai.reader.TextReader.CHARSET_METADATA;

public class DocConvert {


    public static List<Document> convertDocuments(List<EmbedDocument> bizDocuments) {

        List<Document> documents = new ArrayList<>();

        Assert.notEmpty(bizDocuments,  "文档段不能为空");

        List<EmbedDocument> paragraphList = bizDocuments.stream().filter(item -> item.getProblemId() == null).collect(Collectors.toList());

        List<EmbedDocument> problemList = bizDocuments.stream().filter(item -> item.getProblemId() != null).collect(Collectors.toList());

        if (CollUtil.isNotEmpty(paragraphList)){
            documents.addAll(convertParagraphDocuments(paragraphList));
        }

        if (CollUtil.isNotEmpty(problemList)){
            documents.addAll(convertProblemDocuments(problemList));
        }
        return documents;
    }

    private static Collection<? extends Document> convertProblemDocuments(List<EmbedDocument> problemList) {
        return problemList.stream().map(bizDocument -> {

            Assert.notNull(bizDocument.getDocumentId(),  "文档id不能为空");

            Map<String, Object> metaData = buildMetaData(bizDocument);

            metaData.put(DocMetaData.METADATA_PROBLEM_ID, bizDocument.getProblemId());

            return new Document(bizDocument.getDocumentId(), Optional.ofNullable(bizDocument.getProblem()).orElse(bizDocument.getTitle()), metaData);

        }).collect(Collectors.toList());
    }

    private static Collection<? extends Document> convertParagraphDocuments(List<EmbedDocument> paragraphList) {
        return paragraphList.stream().map(bizDocument -> {

            Assert.notNull(bizDocument.getId(),  "文档id不能为空");

            Map<String, Object> metaData = buildMetaData(bizDocument);

            String content = bizDocument.getContent();

            return new Document(bizDocument.getId().toString(), content, metaData);
        }).collect(Collectors.toList());
    }

    private static Map<String, Object> buildMetaData(EmbedDocument bizDocument) {

        Map<String, Object> customMetadata = getMetadata();

        customMetadata.put(METADATA_TITLE, bizDocument.getTitle());

        if (bizDocument.getDocId()!=null) {
            customMetadata.put(METADATA_PARENT_DOC_ID, bizDocument.getDocId().toString());
        }

        customMetadata.put(METADATA_PARAGRAPH_ID, bizDocument.getId().toString());

        customMetadata.put(METADATA_DATASET_ID, bizDocument.getDatasetId().toString());

        customMetadata.put(METADATA_DOC_NAME, bizDocument.getTitle());

        customMetadata.put(METADATA_ACTIVE, Optional.ofNullable(bizDocument.getActive()).orElse(true));

        return customMetadata;
    }

    private static Map<String, Object> getMetadata() {
        Map<String, Object> customMetadata = new HashMap<>();

        customMetadata.put(CHARSET_METADATA, StandardCharsets.UTF_8);

        customMetadata.put(METADATA_TIME, new Date());

        return customMetadata;
    }
}
