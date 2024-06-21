package com.asiainfo.aiagent.main.config;

import dev.langchain4j.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmbeddingModelConfig {
    @Value("${ai.zhipu.apiKey}")
    private String zhipuKey;

    @Value("${ai.qwen.apiKey}")
    private String qwenKey;


//    @Bean
//    public EmbeddingModel embeddingModel() {
//        return ZhipuAiEmbeddingModel.builder()
//                .apiKey(zhipuKey)
//                .model("embedding-2").build();
//    }

    @Bean
    public EmbeddingModel embeddingModel() {
        return QwenEmbeddingModel.builder()
                .apiKey(qwenKey)
                .modelName("text-embedding-v2").build();
    }

}
