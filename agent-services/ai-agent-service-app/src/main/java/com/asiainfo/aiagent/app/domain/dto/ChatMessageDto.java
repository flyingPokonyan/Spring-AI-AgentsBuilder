package com.asiainfo.aiagent.app.domain.dto;

import lombok.Data;

@Data
public class ChatMessageDto {

    private String question;

    private String sessionId;

    private String prompt;

}
