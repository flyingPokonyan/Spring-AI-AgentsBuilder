package com.asiainfo.aiagent.app.controller;


import com.asiainfo.aiagent.app.domain.dto.ChatMessageDto;

import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/v1/chat")
@RequiredArgsConstructor
public class V1ChatController {

    private final ChatService v1ChatService;

    private final ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @PostMapping("/message")
    public Flux<ServerSentEvent<ChatMessageVo>> chat(@RequestBody ChatMessageDto dto) {

        return v1ChatService.streamChat(dto)
                .map(res->  ServerSentEvent.<ChatMessageVo>builder()
                        .data(res)
                        .build()
                )
                //发生异常时发送空对象
                .onErrorResume(e -> Flux.empty());
//                .map(res-> JSONUtil.toJsonStr(ChatMessageVo.builder().content(res).build()));
    }
}
