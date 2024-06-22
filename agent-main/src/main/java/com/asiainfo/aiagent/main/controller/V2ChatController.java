package com.asiainfo.aiagent.main.controller;


import com.asiainfo.aiagent.main.common.ConditionDTO;
import com.asiainfo.aiagent.main.common.R;
import com.asiainfo.aiagent.main.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@Controller
@RequestMapping("/v2/chat")
@RequiredArgsConstructor
public class V2ChatController {

    private final ChatService v2ChatService;

    private final ChatModel chatModel;


    @GetMapping("/test")
    public Flux<String> test(@RequestParam String question){
        return chatModel.stream(question);
    }

    @PostMapping("/message")
    @ResponseBody
    public R<?> chat(@RequestBody ConditionDTO dto) {

        return R.ok(v2ChatService.chat(dto));
    }
}
