package com.agents.builder.main.strategy;

import com.agents.builder.common.core.enums.OperateType;
import com.agents.builder.common.satoken.annotation.CheckTargetOperate;
import com.agents.builder.main.domain.ChatMessage;
import com.agents.builder.main.domain.vo.ChatMessageVo;
import com.agents.builder.main.enums.AppType;
import reactor.core.publisher.Flux;

public interface ChatMessageStrategy {

    @CheckTargetOperate(value = "#chatMessage.app.id",operateType = OperateType.USE)
    Flux<ChatMessageVo> streamChat(ChatMessage chatMessage);

    AppType type();

}
