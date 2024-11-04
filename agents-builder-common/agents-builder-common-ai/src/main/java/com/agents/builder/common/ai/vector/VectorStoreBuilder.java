package com.agents.builder.common.ai.vector;

import com.agents.builder.common.ai.strategy.EmbeddingModelBuilder;
import com.agents.builder.common.ai.strategy.context.EmbeddingModelBuilderContext;
import com.agents.builder.common.core.exception.ServiceException;
import io.micrometer.observation.ObservationRegistry;
import io.milvus.client.MilvusServiceClient;
import io.milvus.param.IndexType;
import io.milvus.param.MetricType;
import io.milvus.param.R;
import io.milvus.param.RpcStatus;
import io.milvus.param.collection.DropCollectionParam;
import io.milvus.param.collection.HasCollectionParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.vectorstore.milvus.MilvusVectorStoreProperties;
import org.springframework.ai.embedding.BatchingStrategy;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.MilvusVectorStore;
import org.springframework.ai.vectorstore.observation.VectorStoreObservationConvention;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
public class VectorStoreBuilder {

    private final MilvusServiceClient milvusClient;

    private final MilvusVectorStoreProperties properties;

    private final BatchingStrategy batchingStrategy;

    private final org.springframework.beans.factory.ObjectProvider<ObservationRegistry> observationRegistry;

    private final ObjectProvider<VectorStoreObservationConvention> customObservationConvention;

    private final EmbeddingModelBuilderContext embeddingModelBuilderContext;

    private Map<EmbeddingModel,MilvusVectorStore> VECTOR_STORE_CACHE = new ConcurrentHashMap<>();


    public MilvusVectorStore build(String provider, String modelName, String apiBase, String apiKey,String collectionName,String databaseName,boolean initialize) {
        EmbeddingModelBuilder embeddingModelBuilder = embeddingModelBuilderContext.getService(provider, () -> new ServiceException("暂不支持该厂商"));

        return build(embeddingModelBuilder.build(apiKey,apiBase,modelName),collectionName,databaseName,initialize);

    }

    public synchronized MilvusVectorStore build(EmbeddingModel embeddingModel,String collectionName,String databaseName,boolean initialize) {
        MilvusVectorStore vectorStore = VECTOR_STORE_CACHE.get(embeddingModel);
        if (vectorStore != null) {
            return vectorStore;
        }
        MilvusVectorStore.MilvusVectorStoreConfig config
                = MilvusVectorStore.MilvusVectorStoreConfig.builder()
                .withCollectionName(Optional.ofNullable(collectionName).orElse(properties.getCollectionName()))
                .withDatabaseName(Optional.ofNullable(databaseName).orElse(properties.getDatabaseName()))
                .withIndexType(IndexType.valueOf(properties.getIndexType().name()))
                .withMetricType(MetricType.valueOf(properties.getMetricType().name()))
                .withIndexParameters(properties.getIndexParameters())
                .withEmbeddingDimension(properties.getEmbeddingDimension()).build();
        MilvusVectorStore milvusVectorStore = new MilvusVectorStore(milvusClient, embeddingModel, config, initialize, batchingStrategy, (ObservationRegistry) observationRegistry.getIfUnique(() -> {
            return ObservationRegistry.NOOP;
        }), (VectorStoreObservationConvention) customObservationConvention.getIfAvailable(() -> {
            return null;
        }));
        VECTOR_STORE_CACHE.put(embeddingModel,milvusVectorStore);

        return milvusVectorStore;
    }

    public void clearCache() {
        VECTOR_STORE_CACHE.clear();
    }

    public void removeCache(EmbeddingModel embeddingModel) {
        VECTOR_STORE_CACHE.remove(embeddingModel);
    }

    public void initialize(EmbeddingModel embeddingModel,String collectionName,String databaseName) {
        try {
            MilvusVectorStore vectorStore = build(embeddingModel, collectionName, databaseName, true);
            VECTOR_STORE_CACHE.put(embeddingModel, vectorStore);
            vectorStore.afterPropertiesSet();
        } catch (Exception e) {
            log.error("初始化向量库失败",e);
            throw new ServiceException("初始化向量库失败");
        }
    }

    public void deleteCollection(String collectionName) {
        Boolean exist = this.milvusClient
                .hasCollection(HasCollectionParam.newBuilder()
                        .withDatabaseName(properties.getDatabaseName())
                        .withCollectionName(collectionName)
                        .build())
                .getData();
        if (!exist) {
            return;
        }
        R<RpcStatus> rpcStatusR = this.milvusClient.dropCollection(DropCollectionParam.newBuilder()
                .withCollectionName(collectionName)
                .withDatabaseName(properties.getDatabaseName()).build());

        if (rpcStatusR.getException()!= null){
            log.error("删除向量库失败",rpcStatusR.getException());
            throw new ServiceException("删除向量库失败");
        }
    }


}
