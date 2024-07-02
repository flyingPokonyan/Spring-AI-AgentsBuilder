package com.asiainfo.aiagent.app.service;


import com.asiainfo.aiagent.app.domain.dto.ChatMessageDto;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import reactor.core.publisher.Flux;

import java.nio.channels.FileChannel;

public interface ChatService {

    Flux<ChatMessageVo> streamChat(ChatMessageDto dto);

    Flux<ChatMessageVo> simpleStreamChat(ChatMessageDto dto);

    Flux<ChatMessageVo> streamChat1(ChatMessageDto dto);
}
