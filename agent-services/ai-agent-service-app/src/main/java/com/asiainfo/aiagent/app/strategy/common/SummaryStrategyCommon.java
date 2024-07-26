package com.asiainfo.aiagent.app.strategy.common;

import com.asiainfo.aiagent.app.advisor.QAAdvisor;
import com.asiainfo.aiagent.app.advisor.SummaryAdvisor;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.memory.AiMessageChatMemory;
import com.asiainfo.aiagent.app.strategy.AppChatStrategy;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.knowledge.constants.DocMetaData;
import com.asiainfo.aiagent.knowledge.enums.DocType;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.ollama.OllamaChatProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.app.constants.PromptPart.DOC_PART;
import static org.springframework.ai.vectorstore.filter.Filter.ExpressionType.*;
import static org.springframework.ai.vectorstore.filter.Filter.ExpressionType.EQ;

@Slf4j
public abstract class SummaryStrategyCommon extends BaseChatStrategy implements AppChatStrategy {


    public SummaryStrategyCommon(ChatClient chatClient, VectorStore vectorStore, OllamaChatProperties properties, AiMessageChatMemory chatMemory) {
        super(chatClient, vectorStore, properties, chatMemory);
    }

    @Override
    public Flux<ChatMessageVo> streamChat(ChatMessageContext context) {
        log.info("streamChat => app: {} => konwledgeId: {}", context.getApp().getName(), context.getKnowledgeIds());

        OllamaOptions options = properties.getOptions();
        options.withTemperature(context.getApp().getModelSetting().getTemperature());

        // 调用大模型生成回答
        return baseStreamResponse(getChatRequest(context).options(options)
                .advisors(advisor -> {

                    // 问答能力
                    advisor.advisors(new SummaryAdvisor(vectorStore, buildSearchRequest(context), DOC_PART));

                    setBaseAdvisor(advisor, context);
                }), context);
    }

    protected abstract ChatClient.ChatClientRequest getChatRequest(ChatMessageContext context);

    /**
     * 在关联的知识库中根据分数限制取出相似度最高的1个文本块
     *
     * @param context context
     * @return {@link SearchRequest}
     */
    private SearchRequest buildSearchRequest(ChatMessageContext context) {
        List<String> knowledgeIds = context.getKnowledgeIds().stream().map(String::valueOf).collect(Collectors.toList());
        // 过滤指定知识库id下的所有被启用的文本块
        System.out.println("knowledgeIds："+knowledgeIds);
        var exp = new Filter.Expression(
                AND,
                new Filter.Expression(AND, new Filter.Expression(IN, new Filter.Key(DocMetaData.METADATA_KNOWLEDGE_ID), new Filter.Value(knowledgeIds)), new Filter.Expression(EQ, new Filter.Key(DocMetaData.METADATA_TYPE), new Filter.Value(SplitType.CUSTOMIZE.getDocType()))),
                new Filter.Expression(EQ, new Filter.Key(DocMetaData.METADATA_ENABLE), new Filter.Value(EnableStatus.ENABLE.getCode()))
        );

        return SearchRequest.query(context.getQuestion())
                .withTopK(context.getApp().getKnowledgeStoreSetting().getTopN())
                .withSimilarityThreshold(Optional.ofNullable(context.getApp().getKnowledgeStoreSetting().getSimilarity()).orElse(DEFAULT_MAX_SCORE))
                .withFilterExpression(exp);

    }
}
