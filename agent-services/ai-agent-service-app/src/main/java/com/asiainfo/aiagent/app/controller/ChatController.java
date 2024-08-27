package com.asiainfo.aiagent.app.controller;

import com.asiainfo.aiagent.app.domain.dto.ChatMessageDto;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.service.ChatService;
import com.asiainfo.aiagent.common.core.domain.R;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.core.exception.StreamException;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/app/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService v2ChatService;

    private final ChatModel chatModel;

    static final String testPrompt = """
            你是一个问题建议助手，你可以根据给定的分类列表生成每个问题对应相关的问题
            你需要遵循以下要求：
            - 生成的问题尽量简短
            - 你需要按照给定的格式回答，不需要解释，不需要出现其他字样
            问题分类列表：
            ---
            {category_list}
            ---
            示例：
            例如给定的问题分类为：
            - 告警意思查询
            - 告警处理方法或建议
            输出格式：
            <告警信息>这条告警什么意思？、丢包率告警如何处理？
            """;

    @GetMapping
    public String test(String message){


        String question = testPrompt.replace("{category_list}", """
            - 告警意思查询
            - 告警处理方法或建议
                """);


        String call = chatModel.call(question);
        System.out.println(call);
        return call;
    }

    @PostMapping(value = "/simple",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<ChatMessageVo>> simpleChat(@RequestBody ChatMessageDto dto){
        return v2ChatService.simpleStreamChat(dto).map(res->  ServerSentEvent.<ChatMessageVo>builder().data(res)
//                        .event("message")
                .build()) //发生异常时发送空对象
                .onErrorResume(e -> Flux.empty());
    }

    @PostMapping("/open")
    public R<String> chatOpen(@RequestBody ChatMessageDto dto) {
        return R.ok("",v2ChatService.chatOpen(dto));
    }


    @PostMapping(value = "/message",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<ChatMessageVo>> chat(@RequestBody ChatMessageDto dto) {

        return v2ChatService.streamChat(dto) .map(res->  ServerSentEvent.<ChatMessageVo>builder()
                        .data(res)
//                        .event("message")
                        .build()
                )
                //发生异常时发送空对象
                .onErrorResume(e -> Flux.empty());
    }
}
