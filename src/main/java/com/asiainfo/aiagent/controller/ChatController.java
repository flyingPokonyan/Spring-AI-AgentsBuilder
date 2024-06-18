package com.asiainfo.aiagent.controller;


import com.asiainfo.aiagent.common.ConditionDTO;
import com.asiainfo.aiagent.common.R;
import com.asiainfo.aiagent.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/message")
    public R<?> chat(@RequestBody ConditionDTO dto) {

        return R.ok(chatService.chat(dto));
    }
}
