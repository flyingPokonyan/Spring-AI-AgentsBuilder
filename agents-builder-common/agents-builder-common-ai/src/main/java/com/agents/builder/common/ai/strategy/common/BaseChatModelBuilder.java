package com.agents.builder.common.ai.strategy.common;

import com.agents.builder.common.ai.strategy.ChatModelBuilder;
import com.agents.builder.common.redis.utils.RedisUtils;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class BaseChatModelBuilder implements ChatModelBuilder {

    public ChatModel build(String apiKey, String baseUrl,String modelName) {
        return getChatModel(apiKey, baseUrl, modelName);
    }

    @Override
    public void invalidCache(String apiKey, String baseUrl, String modelName) {
        String key = baseUrl + apiKey + modelName;
        RedisUtils.del(key);
    }

    public abstract ChatModel getChatModel(String apiKey, String baseUrl, String modelName);
}
