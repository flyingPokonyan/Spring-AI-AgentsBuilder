package com.asiainfo.aiagent.app.domain.vo;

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
    private String sessionId;

    @JsonProperty("is_end")
    private Boolean isEnd;

    private String id;

    private Boolean operate;

    private String contact;

}
