package com.asiainfo.aiagent.app.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResolveDto {



    @NotNull(message = "反馈id不能为空")
    private Long feedbackId;

    private String answer;

    private String prompt;

    /**
     * prompt: 提示词优化
     *
     * doc：文档优化
     *
     */
    @NotBlank(message = "优化策略不能为空")
    private String strategy;
}
