package com.asiainfo.aiagent.app.strategy.impl;

import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.enums.AppChatModel;
import com.asiainfo.aiagent.app.strategy.common.PrecisionStrategyCommon;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.prompt.constants.ParamsConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.ollama.OllamaChatProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 精准问答场景策略实现
 *
 * @author Angus
 * @date 2024/07/02
 */
@Component
@Slf4j
public class PrecisionQaStrategyImpl extends PrecisionStrategyCommon {


    public PrecisionQaStrategyImpl(ChatClient chatClient, VectorStore vectorStore, StoreDocMapper storeDocMapper, IStoreDocSegService docSegService, OllamaChatProperties properties, ThreadPoolTaskExecutor taskExecutor) {
        super(chatClient, vectorStore, storeDocMapper, docSegService, properties, taskExecutor);
    }

    @Override
    public AppChatModel type() {
        return AppChatModel.PRECISION_QA;
    }


    @Override
    protected String buildPrompt(ChatMessageContext context) {
        Map<String, Object> variables = new HashMap<>();
        variables.put(ParamsConstants.QUESTION, context.getQuestion());
        variables.put(ParamsConstants.DATA, context.getRelatedDoc());

        SystemPromptTemplate template = new SystemPromptTemplate(context.getPromptTemplate().getContent());

        Prompt prompt = template.create(variables);

        log.info("问题：{}", prompt.getContents());

        return prompt.getContents();
    }
}
