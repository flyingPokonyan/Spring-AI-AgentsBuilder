package com.agents.builder.main.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class ChatMessageVo {

    private String content;

    @JsonProperty("chat_id")
    private String chatId;

    @JsonProperty("is_end")
    private Boolean isEnd;

    private String id;

    private Boolean operate;

    private String contact;

}
