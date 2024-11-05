package com.agents.builder.common.ai.strategy.common;

import com.agents.builder.common.ai.strategy.EmbeddingModelBuilder;
import org.springframework.ai.embedding.EmbeddingModel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class BaseEmbeddingModelBuilder implements EmbeddingModelBuilder {

    Map<String, EmbeddingModel> CHAT_MODEL_CACHE = new ConcurrentHashMap<>();


    public EmbeddingModel build(String apiKey, String baseUrl,String modelName) {
        EmbeddingModel embeddingModel = CHAT_MODEL_CACHE.get(baseUrl + apiKey + modelName);
        if (embeddingModel != null) {
            return embeddingModel;
        }
        EmbeddingModel newModel = getEmbeddingModel(apiKey, baseUrl,modelName);
        CHAT_MODEL_CACHE.put(baseUrl + apiKey + modelName, newModel);
        return newModel;
    }

    protected abstract EmbeddingModel getEmbeddingModel(String apiKey, String baseUrl,String modelName);

}
