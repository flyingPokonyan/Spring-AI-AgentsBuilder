package com.asiainfo.aiagent.app.strategy.impl;

import com.asiainfo.aiagent.app.constants.PromptPart;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.enums.AppChatMode;
import com.asiainfo.aiagent.app.memory.AiMessageChatMemory;
import com.asiainfo.aiagent.app.strategy.common.SummaryStrategyCommon;
import com.asiainfo.aiagent.app.strategy.common.Test2SqlStrategyCommon;
import org.springframework.ai.autoconfigure.ollama.OllamaChatProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.asiainfo.aiagent.app.constants.PromptPart.QUESTION;


@Component
public class Text2SqlQaStrategyImpl extends Test2SqlStrategyCommon {
    public Text2SqlQaStrategyImpl(ChatClient chatClient, VectorStore vectorStore, OllamaChatProperties properties, AiMessageChatMemory chatMemory) {
        super(chatClient, vectorStore, properties, chatMemory);
    }

    @Override
    public AppChatMode type() {
        return AppChatMode.TEXT2SQL_QA;
    }

    @Override
    protected ChatClient.ChatClientRequest getChatRequest(ChatMessageContext context) {
        return chatClient.prompt()
                .user(user->{
                    user.text(context.getPromptTemplate() + PromptPart.Q_PART.replace(QUESTION, Optional.ofNullable(context.getOptimizedQuestion()).orElse(context.getQuestion())));
                });
    }
}
