package com.asiainfo.aiagent.app.strategy.common;

import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.memory.AiMessageChatMemory;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.autoconfigure.ollama.OllamaChatProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import reactor.core.publisher.Flux;

import java.util.Map;

import static com.asiainfo.aiagent.app.constants.ChatSettings.*;

@RequiredArgsConstructor
public abstract class BaseChatStrategy {

    public static final Double DEFAULT_MAX_SCORE = 0.5;

    public static final Float DEFAULT_TEMPERATURE = 0.0f;

    protected final ChatClient chatClient;

    protected final VectorStore vectorStore;

    protected final OllamaChatProperties properties;

    protected final AiMessageChatMemory chatMemory;

    protected Map<String, Object> getBaseParams(ChatMessageContext context) {
        return Map.of(
                QUESTION_CATEGORY_ID, context.getCategory() == null ? 0 : context.getCategory().getId(),
                QUESTION_ANSWER_ID, context.getChatId(),
                START_TIME, System.currentTimeMillis(),
                APP_ID,context.getApp().getId(),
                QUESTION,context.getQuestion(),
                MEMORY_HISTORY, EnableStatus.ENABLE.getCode().equals(context.getApp().getMultipleWheels()));
    }

    protected void setBaseAdvisor(ChatClient.AdvisorSpec advisorSpec, ChatMessageContext context) {
        // 公共上下文参数
        advisorSpec.params(getBaseParams(context));

        // 开启多轮对话
        chatMemory.useChatHistory(advisorSpec, context.getSessionId(), context.getHisWindowSize());

    }

    protected Flux<ChatMessageVo> baseStreamResponse(ChatClient.ChatClientRequest request, ChatMessageContext context) {
        return request.stream()
                .chatResponse().map(response ->
                        ChatMessageVo.builder()
                                .sessionId(context.getApp().getId().toString())
                                .content(response.getResult().getOutput().getContent())
                                .id(context.getChatId().toString())
                                .isEnd(false)
                                .build()
                ).concatWith(Flux.just(ChatMessageVo.builder()
                        .content("")
                        .sessionId(context.getApp().getId().toString())
                        .isEnd(true)
                        .id(context.getChatId().toString())
                        .build()));
    }
}
