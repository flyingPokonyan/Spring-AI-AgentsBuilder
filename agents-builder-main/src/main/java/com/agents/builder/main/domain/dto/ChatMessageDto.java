package com.agents.builder.main.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ChatMessageDto {

    private String message;

    @JsonProperty("re_chat")
    private Boolean reChat;

    private Long chatId;
}
