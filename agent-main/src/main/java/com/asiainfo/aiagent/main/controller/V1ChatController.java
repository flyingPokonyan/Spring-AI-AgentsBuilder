package com.asiainfo.aiagent.main.controller;


import cn.hutool.json.JSONUtil;
import com.asiainfo.aiagent.app.domain.dto.ConditionDTO;

import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.service.ChatService;
import com.asiainfo.aiagent.common.core.domain.R;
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
    public Flux<ServerSentEvent<ChatMessageVo>> chat(@RequestBody ConditionDTO dto) {

        return v1ChatService.chat(dto)
                .map(res->  ServerSentEvent.<ChatMessageVo>builder()
                        .data(ChatMessageVo.builder()
                                .content(res).build())
                        .build()
                )
                //发生异常时发送空对象
                .onErrorResume(e -> Flux.empty());
//                .map(res-> JSONUtil.toJsonStr(ChatMessageVo.builder().content(res).build()));
    }
}
