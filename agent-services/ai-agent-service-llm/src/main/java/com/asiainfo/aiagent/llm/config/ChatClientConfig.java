package com.asiainfo.aiagent.llm.config;

import org.springframework.ai.autoconfigure.openai.OpenAiChatProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

//    @Bean(name = "ollamaChatClient")
//    public ChatClient ollamaChatClient(ChatModel chatModel, OpenAiChatProperties properties) {
//        return ChatClient.builder(chatModel)
//                .defaultOptions(properties.getOptions())
//                .build();
//    }
}
