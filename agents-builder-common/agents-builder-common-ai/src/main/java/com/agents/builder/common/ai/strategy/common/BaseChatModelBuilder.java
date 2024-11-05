package com.agents.builder.common.ai.strategy.common;

import com.agents.builder.common.ai.strategy.ChatModelBuilder;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class BaseChatModelBuilder implements ChatModelBuilder {

    Map<String, ChatModel> CHAT_MODEL_CACHE = new ConcurrentHashMap<>();


    public ChatModel build(String apiKey, String baseUrl,String modelName) {
        ChatModel chatModel = CHAT_MODEL_CACHE.get(baseUrl + apiKey + modelName);
        if (chatModel != null) {
            return chatModel;
        }
        ChatModel newChatModel = getChatModel(apiKey, baseUrl, modelName);
        CHAT_MODEL_CACHE.put(baseUrl + apiKey + modelName, newChatModel);
        return newChatModel;
    }


    public abstract ChatModel getChatModel(String apiKey, String baseUrl,String modelName);
}
