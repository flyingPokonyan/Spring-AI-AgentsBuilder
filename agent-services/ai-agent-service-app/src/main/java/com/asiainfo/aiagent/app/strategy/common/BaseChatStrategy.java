package com.asiainfo.aiagent.app.strategy.common;

import com.asiainfo.aiagent.app.constants.PromptPart;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.memory.AiMessageChatMemory;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.ollama.OllamaChatProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.Optional;

import static com.asiainfo.aiagent.app.constants.ChatSettings.*;

@RequiredArgsConstructor
@Slf4j
public abstract class BaseChatStrategy {

    private final String questionOptimizePrompt = """
            你是一个问题优化助手，你可以将用户的问题针对指定领域进行优化。
            你需要遵循以下要求：
            - 优化后的问题尽量简练，不要篡改原问题语义
            - 你只需回答优化后的问题，不需要解释，不需要出现除了问题内容以外的字样
            """;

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
                OPTIMIZED_QUESTION, Optional.ofNullable(context.getOptimizedQuestion()).orElse(""),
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
                                .sessionId(context.getSessionId())
                                .content(response.getResult().getOutput().getContent())
                                .id(context.getChatId().toString())
                                .isEnd(false)
                                .build()
                ).concatWith(Flux.just(ChatMessageVo.builder()
                        .content(System.lineSeparator() +"> "+context.getContactTemplate())
                        .contact(context.getContactTemplate())
                        .sessionId(context.getSessionId())
                        .id(context.getChatId().toString())
                        .isEnd(true)
                        .build()));
    }



    protected String questionOptimize(String question) {
        String resQuestion = chatClient.prompt()
                .user(questionOptimizePrompt + PromptPart.Q_PART.replace(PromptPart.QUESTION, question))
                .call().content();
        log.info("优化后问题：{}", resQuestion);
        return resQuestion;
    }


}
