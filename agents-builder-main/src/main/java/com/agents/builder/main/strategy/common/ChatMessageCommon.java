package com.agents.builder.main.strategy.common;

import cn.hutool.core.collection.CollUtil;
import com.agents.builder.common.ai.enums.ModelType;
import com.agents.builder.common.ai.strategy.ChatModelBuilder;
import com.agents.builder.common.ai.strategy.EmbeddingModelBuilder;
import com.agents.builder.common.ai.strategy.context.ChatModelBuilderContext;
import com.agents.builder.common.ai.strategy.context.EmbeddingModelBuilderContext;
import com.agents.builder.common.ai.vector.VectorStoreBuilder;
import com.agents.builder.common.core.exception.StreamException;
import com.agents.builder.main.constants.DocMetaData;
import com.agents.builder.main.domain.Application;
import com.agents.builder.main.domain.ChatMessage;
import com.agents.builder.main.domain.vo.ChatMessageVo;
import com.agents.builder.main.domain.vo.DatasetVo;
import com.agents.builder.main.domain.vo.ModelVo;
import com.agents.builder.main.domain.vo.ParagraphVo;
import com.agents.builder.main.memory.AiMessageChatMemory;
import com.agents.builder.main.service.IDatasetService;
import com.agents.builder.main.service.IModelService;
import com.agents.builder.main.service.IParagraphService;
import com.agents.builder.main.strategy.ChatMessageStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.MilvusVectorStore;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.agents.builder.main.constants.ChatConstants.*;
import static com.agents.builder.main.constants.DocMetaData.METADATA_PARAGRAPH_ID;
import static org.springframework.ai.vectorstore.MilvusVectorStore.DISTANCE_FIELD_NAME;
import static org.springframework.ai.vectorstore.filter.Filter.ExpressionType.*;

@Slf4j
public abstract class ChatMessageCommon implements ChatMessageStrategy {

    @Autowired
    protected ChatModelBuilderContext chatModelBuilderContext;

    @Autowired
    protected EmbeddingModelBuilderContext embeddingModelBuilderContext;

    @Autowired
    protected IModelService modelService;

    @Autowired
    protected VectorStoreBuilder vectorStoreBuilder;

    @Autowired(required = false)
    protected ChatClient chatClient;

    @Autowired(required = false)
    protected VectorStore vectorStore;

    @Autowired
    protected IParagraphService paragraphService;

    @Autowired
    protected ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    protected IDatasetService datasetService;

    @Autowired
    protected AiMessageChatMemory chatMemory;



    protected String problemOptimize(String message,String prompt) {
        return chatClient.prompt().user(setPromptParams(prompt, message,"")).call().content();
    }

    protected List<ParagraphVo> getSimilarityDoc(String question, List<Long> datasetIdList, Application.DatasetSetting datasetSetting) {

        List<DatasetVo> datasetVoList = datasetService.selectVoBatchIds(datasetIdList);

        List<Long> modelIdList = datasetVoList
                .stream().map(DatasetVo::getEmbeddingModeId)
                .collect(Collectors.toList());

        Map<Long, ModelVo> modelVoMap = modelService.getActivedByIdAndType(modelIdList, ModelType.EMBEDDING.getKey()).stream().collect(Collectors.toMap(ModelVo::getId, v -> v));

        List<CompletableFuture<List<ParagraphVo>>> futureList = new ArrayList<>();

        datasetVoList.forEach(datasetVo ->{
            ModelVo modelVo = modelVoMap.get(datasetVo.getEmbeddingModeId());
            MilvusVectorStore milvusVectorStore = buildVectorStore(buildEmbeddingModel(modelVo), "text_" + datasetVo.getId(),null);

            futureList.add(CompletableFuture.supplyAsync(()->similaritySearch(question, datasetSetting, milvusVectorStore), threadPoolTaskExecutor));
        });

        return futureList.stream().flatMap(future-> {
            try {
                return future.get().stream();
            } catch (InterruptedException | ExecutionException e) {
                return new ArrayList<ParagraphVo>().stream();
            }
        }).collect(Collectors.toList());
    }

    private List<ParagraphVo> similaritySearch(String question, Application.DatasetSetting datasetSetting, MilvusVectorStore milvusVectorStore) {
        List<Document> documents = milvusVectorStore.similaritySearch(buildSimilaritySearchRequest(question, datasetSetting));
        if (CollUtil.isEmpty(documents)){
            return Collections.emptyList();
        }
        Map<Long, Float> scoreMap = documents.stream()
                .collect(Collectors.toMap(K -> Long.valueOf((String) K.getMetadata().get(METADATA_PARAGRAPH_ID)), v -> (Float) v.getMetadata().get(DISTANCE_FIELD_NAME),(v1, v2) ->
                        v1 > v2 ? v1 : v2
                ));

        List<ParagraphVo> paragraphVoList = paragraphService.selectVoBatchIds(scoreMap.keySet());

        return paragraphVoList.stream().map(item -> {
            BigDecimal decimal = BigDecimal.valueOf((1 - scoreMap.get(item.getId())));
            item.setSimilarity(decimal.setScale(2, RoundingMode.HALF_UP).doubleValue());
            return item;
        }).sorted(Comparator.comparing(ParagraphVo::getSimilarity).reversed()).collect(Collectors.toList());
    }

    private SearchRequest buildSimilaritySearchRequest(String question, Application.DatasetSetting datasetSetting) {
        return SearchRequest.query(question)
                .withFilterExpression(buildExpression())
                .withTopK(datasetSetting.getTopN())
                .withSimilarityThreshold(datasetSetting.getSimilarity());
    }

    private Filter.Expression buildExpression() {
        return new Filter.Expression(
                AND,
                new Filter.Expression(EQ, new Filter.Key(DocMetaData.METADATA_ACTIVE), new Filter.Value(true))
        );
    }

    protected Map<String, Object> getBaseParams(ChatMessage chatMessage) {
        return Map.of(
                CHAT_RECORD_ID, chatMessage.getRecordId(),
                START_TIME, chatMessage.getStartTime(),
                APP_ID,chatMessage.getApp().getId(),
                QUESTION,chatMessage.getMessage(),
                OPTIMIZED_QUESTION, Optional.ofNullable(chatMessage.getOptimizedProblem()).orElse(chatMessage.getMessage()),
                MEMORY_HISTORY, Optional.ofNullable(chatMessage.getApp().getDialogueNumber()).orElse(0));
    }

    protected ChatModel buildChatModel(ModelVo modelVo){
        ChatModelBuilder builder = chatModelBuilderContext.getService(modelVo.getProvider(), () -> new StreamException("未找到匹配的模型构建器"));
        if (builder==null){
            throw new StreamException("未找到匹配的模型构建器");
        }
        return builder.build(modelVo.getCredential().getApiKey(),modelVo.getCredential().getApiBase(),modelVo.getModelName());
    }

    protected EmbeddingModel buildEmbeddingModel(ModelVo modelVo){
        EmbeddingModelBuilder builder = embeddingModelBuilderContext.getService(modelVo.getProvider(), () -> new StreamException("未找到匹配的模型构建器"));
        if (builder==null){
            throw new StreamException("未找到匹配的模型构建器");
        }
        return builder.build(modelVo.getCredential().getApiKey(),modelVo.getCredential().getApiBase(),modelVo.getModelName());
    }

    protected MilvusVectorStore buildVectorStore(EmbeddingModel embeddingModel,String collectionName,String databaseName){
        return vectorStoreBuilder.build(embeddingModel,collectionName,databaseName,false);
    }

//    protected void setVectorStore(EmbeddingModel embeddingModel){
//        this.vectorStore = buildVectorStore(embeddingModel);
//    }

    protected String setPromptParams(String prompt,String question,String data) {
        return prompt.replace("{question}", question).replace("{data}",data);
    }

    protected Flux<ChatMessageVo> buildStreamReply(String content,ChatMessage chatMessage,boolean isEnd){
        return Flux.just(ChatMessageVo.builder()
                .id(chatMessage.getRecordId())
                .chatId(chatMessage.getChatId())
                .content(content)
                .operate(true)
                .isEnd(isEnd)
                .build());
    }
}
