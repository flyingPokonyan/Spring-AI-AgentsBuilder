package com.asiainfo.aiagent.app.service;


import com.asiainfo.aiagent.app.domain.dto.ConditionDTO;
import reactor.core.publisher.Flux;

public interface ChatService {
    Flux<String> chat(ConditionDTO dto);
}
