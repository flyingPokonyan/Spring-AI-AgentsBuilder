package com.asiainfo.aiagent.app.strategy.impl;

import com.asiainfo.aiagent.app.constants.PromptPart;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.enums.AppChatModel;
import com.asiainfo.aiagent.app.memory.AiMessageChatMemory;
import com.asiainfo.aiagent.app.strategy.common.PrecisionStrategyCommon;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.prompt.constants.ParamsConstants;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import lombok.experimental.SuperBuilder;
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

import static com.asiainfo.aiagent.app.constants.ChatSettings.QUESTION_ANSWER_ID;
import static com.asiainfo.aiagent.app.constants.ChatSettings.QUESTION_CATEGORY_ID;
import static com.asiainfo.aiagent.app.constants.PromptPart.QUESTION;

/**
 * 精准问答场景策略实现
 *
 * @author Angus
 * @date 2024/07/02
 */
@Component
@Slf4j
public class PrecisionQaStrategyImpl extends PrecisionStrategyCommon {


    public PrecisionQaStrategyImpl(ChatClient chatClient, VectorStore vectorStore, OllamaChatProperties properties, AiMessageChatMemory chatMemory) {
        super(chatClient, vectorStore, properties, chatMemory);
    }

    @Override
    public AppChatModel type() {
        return AppChatModel.PRECISION_QA;
    }


    @Override
    protected ChatClient.ChatClientRequest getChatRequest(ChatMessageContext context) {
        return chatClient.prompt()
                .user(user->{
                    user.text(context.getPromptTemplate() + PromptPart.Q_PART.replace(QUESTION,context.getQuestion()));
                });
    }
}
