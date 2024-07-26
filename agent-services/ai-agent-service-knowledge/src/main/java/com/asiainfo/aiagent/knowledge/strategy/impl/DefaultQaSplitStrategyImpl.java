package com.asiainfo.aiagent.knowledge.strategy.impl;

import cn.hutool.core.io.FileUtil;
import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.enums.DocType;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.spliter.QaDefaultSplitter;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.*;

@Service
public class DefaultQaSplitStrategyImpl extends DocSplitCommon {


    private static Set<String> SUPPORT_SUFFIX = Set.of(DocType.MD.getKey(),DocType.TXT.getKey());


    public DefaultQaSplitStrategyImpl(ChatModel chatModel) {
        super(chatModel);
    }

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
            storeDocSegVo.setDocType((String) doc.getMetadata().get(METADATA_TYPE));
            storeDocSegVo.setEnabled((Integer) doc.getMetadata().get(METADATA_ENABLE));
            return storeDocSegVo;
        }).collect(Collectors.toList());

        storeDocVo.setDocuments(segVoList);
        storeDocVo.setTitle(fileName);
        return storeDocVo;
    }

    @Override
    protected List<Document> getDocuments(MultipartFile file, SplitDto dto) {
        TikaDocumentReader docReader = new TikaDocumentReader(file.getResource());


        QaDefaultSplitter splitter = new QaDefaultSplitter();
        List<Document> segDocments = splitter.apply(docReader.read());


        return segDocments.stream().map(document -> {
            Map<String, Object> metadata = document.getMetadata();
            String title = getDefaultTitle(document.getContent());
            metadata.put(METADATA_TYPE, type().getDocType());
            metadata.put(METADATA_TITLE,title);
            metadata.put(METADATA_CONTENT, document.getContent());
            return new Document(title, metadata);
        }).collect(Collectors.toList());
    }





    @Override
    public SplitType type() {
        return SplitType.DEFAULT_QA;
    }

    @Override
    public Boolean isSupport(MultipartFile file) {
        String suffix = FileUtil.getSuffix(file.getOriginalFilename());
        if (StringUtils.isEmpty(suffix)){
            return false;
        }
        return SUPPORT_SUFFIX.contains(suffix);
    }


}
