package com.asiainfo.aiagent.app.controller;

import com.asiainfo.aiagent.app.domain.dto.ChatMessageDto;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.service.ChatService;
import com.asiainfo.aiagent.common.core.domain.R;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.core.exception.StreamException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/app/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService v2ChatService;

    @GetMapping
    public Flux<ServerSentEvent<String>> test(Integer appId){
        if (appId == null){
            throw new StreamException("服务异常");
        }
        return Flux.just(ServerSentEvent.<String>builder().data("success")
                .event("message").build())
                .onErrorResume(e -> Flux.just(ServerSentEvent.<String>builder().data("error")
                        .event("message").build()));
    }

    @PostMapping(value = "/simple",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<ChatMessageVo>> simpleChat(@RequestBody ChatMessageDto dto){
        return v2ChatService.simpleStreamChat(dto).map(res->  ServerSentEvent.<ChatMessageVo>builder().data(res)
                        .event("message")
                .build()) //发生异常时发送空对象
                .onErrorResume(e -> Flux.empty());
    }

    @PostMapping("/open")
    public R<String> chatOpen(@RequestBody ChatMessageDto dto) {
        return R.ok(v2ChatService.chatOpen(dto));
    }


    @PostMapping(value = "/message",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<ChatMessageVo>> chat(@RequestBody ChatMessageDto dto) {

        return v2ChatService.streamChat(dto) .map(res->  ServerSentEvent.<ChatMessageVo>builder()
                        .data(res)
                        .event("message")
                        .build()
                )
                //发生异常时发送空对象
                .onErrorResume(e -> Flux.empty());
    }
}
