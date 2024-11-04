package com.agents.builder.common.ai.vector;

import io.micrometer.observation.ObservationRegistry;
import io.milvus.client.MilvusServiceClient;
import io.milvus.param.IndexType;
import io.milvus.param.MetricType;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.autoconfigure.vectorstore.milvus.MilvusVectorStoreProperties;
import org.springframework.ai.embedding.BatchingStrategy;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.MilvusVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.observation.VectorStoreObservationConvention;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class VectorStoreBuilder {

    private final MilvusServiceClient milvusClient;

    private final MilvusVectorStoreProperties properties;

    private final BatchingStrategy batchingStrategy;

    private final org.springframework.beans.factory.ObjectProvider<ObservationRegistry> observationRegistry;

    private final ObjectProvider<VectorStoreObservationConvention> customObservationConvention;

    private Map<EmbeddingModel,VectorStore> VECTOR_STORE_CACHE = new ConcurrentHashMap<>();

    public synchronized VectorStore build(EmbeddingModel embeddingModel) {
        VectorStore vectorStore = VECTOR_STORE_CACHE.get(embeddingModel);
        if (vectorStore != null) {
            return vectorStore;
        }
        MilvusVectorStore.MilvusVectorStoreConfig config = MilvusVectorStore.MilvusVectorStoreConfig.builder().withCollectionName(properties.getCollectionName()).withDatabaseName(properties.getDatabaseName()).withIndexType(IndexType.valueOf(properties.getIndexType().name())).withMetricType(MetricType.valueOf(properties.getMetricType().name())).withIndexParameters(properties.getIndexParameters()).withEmbeddingDimension(properties.getEmbeddingDimension()).build();
        MilvusVectorStore milvusVectorStore = new MilvusVectorStore(milvusClient, embeddingModel, config, false, batchingStrategy, (ObservationRegistry) observationRegistry.getIfUnique(() -> {
            return ObservationRegistry.NOOP;
        }), (VectorStoreObservationConvention) customObservationConvention.getIfAvailable(() -> {
            return null;
        }));
        VECTOR_STORE_CACHE.put(embeddingModel,milvusVectorStore);
        return milvusVectorStore;
    }
}
