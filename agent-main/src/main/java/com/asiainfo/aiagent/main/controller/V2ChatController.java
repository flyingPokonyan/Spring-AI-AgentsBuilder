package com.asiainfo.aiagent.main.controller;


import com.asiainfo.aiagent.main.common.ConditionDTO;
import com.asiainfo.aiagent.main.common.R;
import com.asiainfo.aiagent.main.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v2/chat")
@RequiredArgsConstructor
public class V2ChatController {

    private final ChatService v2ChatService;

    @PostMapping("/message")
    public R<?> chat(@RequestBody ConditionDTO dto) {

        return R.ok(v2ChatService.chat(dto));
    }
}
