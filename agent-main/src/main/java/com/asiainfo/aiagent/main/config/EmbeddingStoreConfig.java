package com.asiainfo.aiagent.main.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmbeddingStoreConfig {

    @Bean("memoryEmbeddingStore")
    public EmbeddingStore<TextSegment> embeddingStore()
    {
        return new InMemoryEmbeddingStore<>();
    }
}
