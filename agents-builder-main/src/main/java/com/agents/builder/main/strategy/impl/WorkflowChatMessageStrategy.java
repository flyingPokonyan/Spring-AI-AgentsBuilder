package com.agents.builder.main.strategy.impl;

import com.agents.builder.common.core.workflow.WorkflowExecutor;
import com.agents.builder.common.core.workflow.chain.ChainResult;
import com.agents.builder.main.domain.ApplicationChatRecord;
import com.agents.builder.main.domain.ChatMessage;
import com.agents.builder.main.domain.vo.ChatMessageVo;
import com.agents.builder.main.enums.AppType;
import com.agents.builder.main.service.IApplicationChatRecordService;
import com.agents.builder.main.strategy.common.ChatMessageCommon;
import com.alibaba.fastjson2.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.MessageAggregator;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * workflow chat message strategy
 *
 * @author Angus
 * @date 2024/11/07
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WorkflowChatMessageStrategy extends ChatMessageCommon {

    private final WorkflowExecutor workflowExecutor;

    private final IApplicationChatRecordService chatRecordService;

    @Override
    public Flux<ChatMessageVo> streamChat(ChatMessage chatMessage) {

        ChainResult chainResult = null;
        try {
            chainResult = workflowExecutor.execute(Map.of("question", chatMessage.getMessage(),
                    "session_id", chatMessage.getChatId().toString(),
                    "isTempChat",chatMessage.getIsTempChat(),
                    "record_id", chatMessage.getChatId()), chatMessage.getApp().getWorkFlow());
        } catch (Exception e) {
            log.error("工作流执行发生异常",e);
            return Flux.just(buildChatMessageVo(e.getMessage(), chatMessage,false))
                    .concatWith(buildStreamReply("",chatMessage,true));
        }

        ChainResult finalChainResult = chainResult;
        return new MessageAggregator().aggregate(chainResult.getStreamResponse(), chatResponse -> {
            List<String> answer = chatResponse.getResults()
                    .stream()
                    .map(g -> g.getOutput().getContent())
                    .toList();

            ApplicationChatRecord chatRecord = ApplicationChatRecord.builder()
                    .id(chatMessage.getRecordId())
                    .problemText(chatMessage.getMessage())
                    .answerText(answer.get(0))
                    .applicationId(chatMessage.getApp().getId())
                    .details(finalChainResult.getNodeDetails())
                    .chatId(chatMessage.getChatId())
                    .build();
            // 保存对话记录
            if (chatMessage.getIsTempChat()) {
                tempChatMemory.saveToCache(chatRecord);
            }else {
                chatRecordService.insert(chatRecord);
            }

        }).map(response -> buildChatMessageVo(response.getResult().getOutput().getContent(),chatMessage,false)).concatWith(buildStreamReply("",chatMessage,true));
    }

    @Override
    public AppType type() {
        return AppType.WORKFLOW;
    }
}
