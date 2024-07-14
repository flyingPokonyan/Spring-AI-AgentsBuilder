package com.asiainfo.aiagent.app.domain.vo;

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

    private String appId;

    private Boolean isEnd;

    private String chatId;

    private Boolean operate;
}
