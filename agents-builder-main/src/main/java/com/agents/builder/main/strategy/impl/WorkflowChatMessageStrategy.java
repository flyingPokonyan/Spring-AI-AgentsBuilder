package com.agents.builder.main.strategy.impl;

import com.agents.builder.main.domain.ChatMessage;
import com.agents.builder.main.domain.vo.ChatMessageVo;
import com.agents.builder.main.enums.AppType;
import com.agents.builder.main.strategy.common.ChatMessageCommon;
import reactor.core.publisher.Flux;

public class WorkflowChatMessageStrategy extends ChatMessageCommon {
    @Override
    public Flux<ChatMessageVo> streamChat(ChatMessage chatMessage) {
        return null;
    }

    @Override
    public AppType type() {
        return AppType.WORKFLOW;
    }
}
