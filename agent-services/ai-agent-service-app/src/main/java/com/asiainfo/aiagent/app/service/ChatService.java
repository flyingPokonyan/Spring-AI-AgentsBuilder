package com.asiainfo.aiagent.app.service;


import com.asiainfo.aiagent.app.domain.dto.ConditionDTO;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import reactor.core.publisher.Flux;

public interface ChatService {
    Flux<ChatMessageVo> chat(ConditionDTO dto);
}
