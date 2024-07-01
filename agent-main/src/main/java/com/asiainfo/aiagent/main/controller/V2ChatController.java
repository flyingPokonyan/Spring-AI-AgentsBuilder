package com.asiainfo.aiagent.main.controller;


import cn.hutool.json.JSONUtil;
import com.asiainfo.aiagent.app.domain.dto.ConditionDTO;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/v2/chat")
@RequiredArgsConstructor
public class V2ChatController {

    private final ChatService v2ChatService;

    private final ChatModel chatModel;


    @GetMapping("/test")
    public Flux<String> test(@RequestParam String question){
        ConditionDTO dto = new ConditionDTO();
        dto.setQuestion(question);
        return v2ChatService.chat(dto).map(res-> JSONUtil.toJsonStr(ChatMessageVo.builder().content(res).build()));

    }

    @PostMapping(value = "/message",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<ChatMessageVo>> chat(@RequestBody ConditionDTO dto) {
        return v2ChatService.chat(dto) .map(res->  ServerSentEvent.<ChatMessageVo>builder()
                        .data(ChatMessageVo.builder()
                                .content(res.replace("\n\n","\n")).build())
                        .build()
                )
                //发生异常时发送空对象
                .onErrorResume(e -> Flux.empty());
    }
}
