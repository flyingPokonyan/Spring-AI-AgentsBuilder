package com.agents.builder.main.strategy.impl;

import com.agents.builder.main.domain.dto.SplitDto;
import com.agents.builder.main.domain.vo.DocumentVo;
import com.agents.builder.main.enums.DocType;
import com.agents.builder.main.spliter.CustomizeSplitter;
import com.agents.builder.main.strategy.common.DocSplitCommon;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

@Service
public class DefaultSplitStrategy extends DocSplitCommon {
    @Override
    public DocumentVo smartSplit(MultipartFile file) {
        TikaDocumentReader reader = new TikaDocumentReader(file.getResource());
        TokenTextSplitter textSplitter = new TokenTextSplitter();
        List<Document> documentList = textSplitter.split(reader.get());
        return setDocBaseInfo(file, documentList);
    }

    @Override
    public DocumentVo split(MultipartFile file, SplitDto dto) {
        TikaDocumentReader reader = new TikaDocumentReader(file.getResource());
        CustomizeSplitter textSplitter = new CustomizeSplitter(dto.getPatterns(), dto.getLimit(), dto.getWithFilter());
        List<Document> documentList = textSplitter.split(reader.get());
        return setDocBaseInfo(file, documentList);
    }

    @Override
    public Set<DocType> docTypes() {
        return Set.of(DocType.PDF,DocType.DOC,DocType.DOCX,DocType.HTML);
    }
}
