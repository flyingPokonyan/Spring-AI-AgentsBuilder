package com.asiainfo.aiagent.main.controller;


import cn.hutool.json.JSONNull;
import cn.hutool.json.JSONUtil;
import com.asiainfo.aiagent.app.domain.dto.ConditionDTO;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.service.ChatService;
import com.asiainfo.aiagent.common.core.domain.R;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Controller;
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

    @GetMapping("/message")
    public Flux<String> chat(@RequestParam String question) {
        ConditionDTO dto = new ConditionDTO();
        dto.setQuestion(question);
        return v2ChatService.chat(dto);
    }
}
