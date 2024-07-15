package com.asiainfo.aiagent.app.strategy.impl;

import com.asiainfo.aiagent.app.constants.PromptPart;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.enums.AppChatModel;
import com.asiainfo.aiagent.app.memory.AiMessageChatMemory;
import com.asiainfo.aiagent.app.strategy.common.PrecisionStrategyCommon;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.ollama.OllamaChatProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import static com.asiainfo.aiagent.app.constants.PromptPart.QUESTION;

@Component
@Slf4j
public class DefaultStrategyImpl extends PrecisionStrategyCommon {
    public DefaultStrategyImpl(ChatClient chatClient, VectorStore vectorStore, OllamaChatProperties properties, AiMessageChatMemory chatMemory) {
        super(chatClient, vectorStore, properties, chatMemory);
    }

    @Override
    public AppChatModel type() {
        return AppChatModel.NONE;
    }

    @Override
    protected ChatClient.ChatClientRequest getChatRequest(ChatMessageContext context) {
        return chatClient.prompt()
                .user(user->{
                    user.text(context.getPromptTemplate() + PromptPart.Q_PART.replace(QUESTION,context.getQuestion()));
                });
    }
}
