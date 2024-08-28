package com.asiainfo.aiagent.knowledge.strategy.impl;

import cn.hutool.core.io.FileUtil;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.enums.DocType;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.spliter.CustomizeSplitter;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.rowset.serial.SerialException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.*;
import static com.asiainfo.aiagent.knowledge.spliter.CustomizeSplitter.DEFAULT_SEG_LENGTH;

@Service
public class CustomizeSplitImpl extends DocSplitCommon {

    private static final Set<String> keySet = Set.of("\n","\r","\0",",",".");

    private static Set<String> SUPPORT_SUFFIX
            = Set.of(DocType.MD.getKey(),
            DocType.TXT.getKey(),
            DocType.DOC.getKey(),
            DocType.DOCX.getKey(),
            DocType.PDF.getKey());



    public CustomizeSplitImpl(ChatModel chatModel) {
        super(chatModel);
    }

    @Override
    public SplitType type() {
        return SplitType.CUSTOMIZE;
    }

    @Override
    protected StoreDocVo convertDocuments(List<Document> documents, String fileName) {
        StoreDocVo storeDocVo = new StoreDocVo();
        List<StoreDocSegVo> segVoList = documents.stream().map(doc -> {
            Map<String, Object> metadata = doc.getMetadata();
            StoreDocSegVo storeDocSegVo = new StoreDocSegVo();
            storeDocSegVo.setBlockId(doc.getId());
            storeDocSegVo.setContent(doc.getContent());
            storeDocSegVo.setCharCount(Long.valueOf(doc.getContent().length()));
            storeDocSegVo.setSegTitleAsQuestion((Boolean) doc.getMetadata().get(METADATA_TITLE_AS_Q));
            storeDocSegVo.setTitle((String) metadata.get(METADATA_TITLE));
            storeDocSegVo.setDocType((String) doc.getMetadata().get(METADATA_TYPE));
            storeDocSegVo.setEnabled((Integer) doc.getMetadata().get(METADATA_ENABLE));

            return storeDocSegVo;
        }).collect(Collectors.toList());
        storeDocVo.setDocuments(segVoList);
        storeDocVo.setTitle(fileName);
        return storeDocVo;
    }

    @Override
    protected Boolean isSupport(MultipartFile file) {
        String suffix = FileUtil.getSuffix(file.getOriginalFilename());
        if (StringUtils.isEmpty(suffix)){
            return false;
        }
        return SUPPORT_SUFFIX.contains(suffix);
    }

    @Override
    protected List<Document> getDocuments(MultipartFile file, SplitDto dto) {
        handleParam(dto);

        TikaDocumentReader docReader = new TikaDocumentReader(file.getResource());

        CustomizeSplitter splitter = new CustomizeSplitter(dto.getSplitKey().get(0),dto.getSegLength(),dto.isAutoClean());

        List<Document> segDocments = splitter.apply(docReader.read());

        if (dto.isGenerateTitle()){
            segDocments = smartSummaryTitle(segDocments);
        }

        return segDocments.stream().map(document -> {
            Map<String, Object> metadata = document.getMetadata();

            metadata.put(METADATA_TYPE, type().getDocType());
//            metadata.put(METADATA_TYPE, dto.getSegTitleAsQuestion() ? SplitType.DEFAULT_QA.getDocType() : type().getDocType());


            metadata.put(METADATA_TITLE_AS_Q, dto.getSegTitleAsQuestion());

            metadata.put(METADATA_TITLE, Optional.ofNullable(metadata.get(SECTION_SUMMARY_METADATA_KEY)).orElse(getDefaultTitle(document.getContent())));

            return document;
        }).collect(Collectors.toList());
    }

    private void handleParam(SplitDto dto) {
        dto.setSegLength(Optional.ofNullable(dto.getSegLength()).orElse(DEFAULT_SEG_LENGTH));

        for (String splitKey : dto.getSplitKey()) {
            if (StringUtils.hasText(splitKey)){
                if (keySet.contains(splitKey)){
                    throw new ServiceException("非法字符");
                }
            }
        }

    }


}
