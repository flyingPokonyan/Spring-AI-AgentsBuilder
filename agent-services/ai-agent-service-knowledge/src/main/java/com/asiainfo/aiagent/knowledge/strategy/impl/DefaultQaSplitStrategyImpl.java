package com.asiainfo.aiagent.knowledge.strategy.impl;

import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.spliter.QaDefaultSplitter;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.*;

@Service
public class DefaultQaSplitStrategyImpl extends DocSplitCommon {


    @Override
    protected StoreDocVo convertDocuments(List<Document> documents,String fileName) {
        StoreDocVo storeDocVo = new StoreDocVo();
        List<StoreDocSegVo> segVoList = documents.stream().map(doc -> {
            Map<String, Object> metadata = doc.getMetadata();
            String content = (String) metadata.get(METADATA_CONTENT);
            StoreDocSegVo storeDocSegVo = new StoreDocSegVo();
            storeDocSegVo.setBlockId(doc.getId());
            storeDocSegVo.setContent(content);
            storeDocSegVo.setCharCount(Long.valueOf(content.length()));
            storeDocSegVo.setTitle(doc.getContent());
            return storeDocSegVo;
        }).collect(Collectors.toList());

        storeDocVo.setDocuments(segVoList);
        storeDocVo.setTitle(fileName);
        return storeDocVo;
    }

    @Override
    protected List<Document> getDocuments(TextReader textReader) {
        String docName = (String) textReader.getCustomMetadata().get(METADATA_DOC_NAME);

        QaDefaultSplitter splitter = new QaDefaultSplitter();
        List<Document> segDocments = splitter.apply(textReader.get());
        setBaseMetaData(docName,segDocments);

        return segDocments.stream().map(document -> {
            Map<String, Object> metadata = document.getMetadata();
            String title = getTitle(document.getContent());
            metadata.put(METADATA_TYPE, type().getKey());
            metadata.put(METADATA_TITLE,title);
            metadata.put(METADATA_CONTENT, document.getContent());
            return new Document(title, metadata);
        }).collect(Collectors.toList());
    }


    public String getTitle(String content) {
        for (String s : content.split("\n")) {
            if (StringUtils.hasText(s)){
                return s;
            }
        }
        return null;
    }


    @Override
    public SplitType type() {
        return SplitType.DEFAULT_QA;
    }


}
