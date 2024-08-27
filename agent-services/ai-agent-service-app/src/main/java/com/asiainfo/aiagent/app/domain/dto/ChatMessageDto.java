package com.asiainfo.aiagent.app.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatMessageDto {

    @NotBlank(message = "问题不能为空")
    private String question;

    @NotBlank(message = "会话ID不能为空")
    private Long sessionId;

    private String prompt;

    private Long appId;

    private String sessionType;

    private Integer appType;

    private String sessionName;

}
