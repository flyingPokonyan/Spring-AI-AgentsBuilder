package com.asiainfo.aiagent.app.strategy.common;

import com.asiainfo.aiagent.app.advisor.QAAdvisor;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.memory.AiMessageChatMemory;
import com.asiainfo.aiagent.app.strategy.AppChatStrategy;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.knowledge.constants.DocMetaData;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.ollama.OllamaChatProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.Optional;

import static com.asiainfo.aiagent.app.constants.ChatSettings.*;
import static com.asiainfo.aiagent.app.constants.PromptPart.DOC_PART;
import static org.springframework.ai.vectorstore.filter.Filter.ExpressionType.IN;

@RequiredArgsConstructor
@Slf4j
public abstract class PrecisionStrategyCommon implements AppChatStrategy {

    public static final Double DEFAULT_MAX_SCORE = 0.5;

    public static final Float DEFAULT_TEMPERATURE = 0.0f;

    protected final ChatClient chatClient;

    private final VectorStore vectorStore;

    private final OllamaChatProperties properties;

    private final AiMessageChatMemory chatMemory;

    @Override
    @SneakyThrows
    public Flux<ChatMessageVo> streamChat(ChatMessageContext context) {
        log.info("streamChat => app: {} => konwledgeId: {}", context.getApp().getName(), context.getKnowledgeIds());

        OllamaOptions options = properties.getOptions();
        options.withTemperature(DEFAULT_TEMPERATURE);

        Long chatId = IdWorker.getId();
        // 调用大模型生成回答
        return getChatRequest(context).options(options)
                .advisors(advisor -> {
                    // 上下文参数
                    advisor.params(Map.of(
                            QUESTION_CATEGORY_ID, context.getCategory() == null ? 0 : context.getCategory().getId(),
                            QUESTION_ANSWER_ID, chatId,
                            START_TIME, System.currentTimeMillis()));

                    if (EnableStatus.ENABLE.getCode().equals(context.getApp().getMultipleWheels())) {
                        // 开启多轮对话
                        chatMemory.useChatHistory(advisor, context.getSessionId(), null);
                    }
                    // 问答能力
                    advisor.advisors(new QAAdvisor(vectorStore, buildSearchRequest(context), DOC_PART));

                }).stream()
                .chatResponse().map(response ->
                        ChatMessageVo.builder()
                                .appId(context.getApp().getId().toString())
                                .content(response.getResult().getOutput().getContent())
                                .isEnd(false)
                                .build()
                ).concatWith(Flux.just(ChatMessageVo.builder()
                        .content("")
                        .appId(context.getApp().getId().toString())
                        .isEnd(true)
                        .chatId(chatId.toString())
                        .build()));
    }

    protected abstract ChatClient.ChatClientRequest getChatRequest(ChatMessageContext context);

    /**
     * 在关联的知识库中根据分数限制取出相似度最高的1个文本块
     *
     * @param context context
     * @return {@link SearchRequest}
     */
    private SearchRequest buildSearchRequest(ChatMessageContext context) {
        return SearchRequest.query(context.getQuestion())
                .withTopK(1)
                .withSimilarityThreshold(Optional.ofNullable(context.getApp().getKnowledgeStoreSetting().getSimilarity()).orElse(DEFAULT_MAX_SCORE))
                .withFilterExpression(new Filter.Expression(IN, new Filter.Key(DocMetaData.METADATA_KNOWLEDGE_ID), new Filter.Value(context.getKnowledgeIds())))
                ;

    }


}
