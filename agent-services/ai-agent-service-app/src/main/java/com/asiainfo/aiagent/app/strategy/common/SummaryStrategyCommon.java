package com.asiainfo.aiagent.app.strategy.common;

import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.strategy.AppChatStrategy;
import reactor.core.publisher.Flux;

public abstract class SummaryStrategyCommon implements AppChatStrategy {
    @Override
    public Flux<ChatMessageVo> streamChat(ChatMessageContext context) {

        // 根据分数限制取出相似度最高的N个文本块

        // ReRank重排
        return null;
    }
}
