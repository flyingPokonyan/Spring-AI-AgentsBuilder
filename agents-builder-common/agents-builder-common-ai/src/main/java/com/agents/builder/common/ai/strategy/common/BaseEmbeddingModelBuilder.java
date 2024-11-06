package com.agents.builder.common.ai.strategy.common;

import com.agents.builder.common.ai.strategy.EmbeddingModelBuilder;
import com.agents.builder.common.redis.utils.RedisUtils;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class BaseEmbeddingModelBuilder implements EmbeddingModelBuilder {

    private static long expiredTime = 24*60*60;


    public EmbeddingModel build(String apiKey, String baseUrl,String modelName) {
        String key = baseUrl + apiKey + modelName;
        EmbeddingModel embeddingModel = (EmbeddingModel) RedisUtils.get(key);
        if (embeddingModel != null) {
            RedisUtils.expire(key,expiredTime);
            return embeddingModel;
        }
        EmbeddingModel newModel = getEmbeddingModel(apiKey, baseUrl,modelName);
        RedisUtils.set(key,newModel,expiredTime);
        return newModel;
    }

    @Override
    public void invalidCache(String apiKey, String baseUrl, String modelName) {
        String key = baseUrl + apiKey + modelName;
        RedisUtils.del(key);
    }

    protected abstract EmbeddingModel getEmbeddingModel(String apiKey, String baseUrl,String modelName);

}
