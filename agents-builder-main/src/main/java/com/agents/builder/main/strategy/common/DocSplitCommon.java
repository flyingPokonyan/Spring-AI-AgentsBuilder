package com.agents.builder.main.strategy.common;

import cn.hutool.core.util.StrUtil;
import com.agents.builder.main.constants.DocMetaData;
import com.agents.builder.main.domain.vo.DocumentVo;
import com.agents.builder.main.domain.vo.ParagraphVo;
import com.agents.builder.main.strategy.DocSplitStrategy;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.document.Document;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

public abstract class DocSplitCommon implements DocSplitStrategy {

    protected List<ParagraphVo> document2ParagraphVo(List<Document> documentList) {
        return documentList.stream().map(document -> {
            ParagraphVo paragraphVo = new ParagraphVo();
            paragraphVo.setContent(document.getContent());
            paragraphVo.setTitle((String) document.getMetadata().get(DocMetaData.METADATA_TITLE));
            return paragraphVo;
        }).collect(Collectors.toList());
    }

    public String getTitle(String content) {
        for (String s : content.split("\n")) {
            if (StrUtil.isNotBlank(s)) {
                return s;
            }
        }
        return null;
    }

    @NotNull
    protected DocumentVo setDocBaseInfo(MultipartFile file, List<Document> documentList) {
        documentList.forEach(document -> document.getMetadata().put(DocMetaData.METADATA_TITLE,getTitle(document.getContent())));
        DocumentVo documentVo = new DocumentVo();
        documentVo.setName(file.getOriginalFilename());
        documentVo.setContent(document2ParagraphVo(documentList));
        return documentVo;
    }
}
