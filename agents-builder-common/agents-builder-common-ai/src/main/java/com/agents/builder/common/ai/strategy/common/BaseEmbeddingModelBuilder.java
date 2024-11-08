package com.agents.builder.common.ai.strategy.common;

import com.agents.builder.common.ai.strategy.EmbeddingModelBuilder;
import com.agents.builder.common.redis.utils.RedisUtils;
import org.springframework.ai.autoconfigure.vectorstore.milvus.MilvusVectorStoreProperties;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class BaseEmbeddingModelBuilder implements EmbeddingModelBuilder {

    @Autowired
    protected MilvusVectorStoreProperties milvusVectorStoreProperties;

    public EmbeddingModel build(String apiKey, String baseUrl,String modelName) {
        return getEmbeddingModel(apiKey, baseUrl,modelName);
    }

    @Override
    public void invalidCache(String apiKey, String baseUrl, String modelName) {
        String key = baseUrl + apiKey + modelName;
        RedisUtils.del(key);
    }

    protected abstract EmbeddingModel getEmbeddingModel(String apiKey, String baseUrl,String modelName);

}
