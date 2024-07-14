package com.asiainfo.aiagent.app.service;


import com.asiainfo.aiagent.app.domain.dto.ChatMessageDto;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import reactor.core.publisher.Flux;

public interface ChatService {


    Flux<ChatMessageVo> simpleStreamChat(ChatMessageDto dto);

    Flux<ChatMessageVo> streamChat(ChatMessageDto dto);

    String chatOpen(ChatMessageDto dto);
}
