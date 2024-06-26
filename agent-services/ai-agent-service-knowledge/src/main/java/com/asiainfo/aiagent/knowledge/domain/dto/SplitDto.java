package com.asiainfo.aiagent.knowledge.domain.dto;


import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SplitDto {

    /**
     * smart: 智能分段
     * hight-level: 高级分段
     */
    @NotBlank(message = "分段类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String splitType;

    private String splitKey;

    private Integer segLength;

    private boolean autoClean;

}
