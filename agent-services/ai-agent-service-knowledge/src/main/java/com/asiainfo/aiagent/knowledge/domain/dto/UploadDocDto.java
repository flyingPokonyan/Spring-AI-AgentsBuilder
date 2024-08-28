package com.asiainfo.aiagent.knowledge.domain.dto;

import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocBo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class UploadDocDto {

    /**
     * qa: 问答对
     * text：普通文档
     */
    @NotBlank(message = "docType 不能为空", groups = { AddGroup.class })
    private String docType;

    @NotEmpty(message = "docType 不能为空", groups = { AddGroup.class })
    private List<StoreDocBo> documents;

    @NotNull(message = "knowledgeId 不能为空", groups = { AddGroup.class })
    private Long knowledgeId;

    private Boolean segTitleAsQuestion;
}
