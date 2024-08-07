package com.asiainfo.aiagent.app.strategy;

import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.enums.AppChatMode;
import reactor.core.publisher.Flux;

public interface AppChatStrategy {

    AppChatMode type();

    Flux<ChatMessageVo> streamChat(ChatMessageContext context);

}
