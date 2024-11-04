package com.agents.builder.main.strategy.common;

import com.agents.builder.common.ai.strategy.ChatModelBuilder;
import com.agents.builder.common.ai.strategy.EmbeddingModelBuilder;
import com.agents.builder.common.ai.strategy.context.ChatClientBuilderContext;
import com.agents.builder.common.ai.strategy.context.EmbeddingModelBuilderContext;
import com.agents.builder.common.ai.vector.VectorStoreBuilder;
import com.agents.builder.common.core.exception.ServiceException;
import com.agents.builder.common.core.exception.StreamException;
import com.agents.builder.main.domain.Application;
import com.agents.builder.main.domain.vo.ModelVo;
import com.agents.builder.main.service.IModelService;
import com.agents.builder.main.strategy.ChatMessageStrategy;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public abstract class ChatMessageCommon implements ChatMessageStrategy {

    @Autowired
    protected ChatClientBuilderContext chatClientBuilderContext;

    @Autowired
    protected EmbeddingModelBuilderContext embeddingModelBuilderContext;

    @Autowired
    protected IModelService modelService;

    @Autowired
    protected VectorStoreBuilder vectorStoreBuilder;

    @Autowired(required = false)
    protected ChatClient chatClient;

    protected String problemOptimize(String message,String prompt) {
        return chatClient.prompt().user(prompt.replace("{question}", message)).call().content();
    }

    protected List getSimilarityDoc(String question, List<Long> datasetIdList, Application.DatasetSetting datasetSetting) {
        return null;
    }

    protected ChatModel buildChatModel(ModelVo modelVo){
        ChatModelBuilder builder = chatClientBuilderContext.getService(modelVo.getProvider(), () -> new StreamException("未找到匹配的模型构建器"));
        if (builder==null){
            throw new StreamException("未找到匹配的模型构建器");
        }
        return builder.build(modelVo.getCredential().getApiKey(),modelVo.getCredential().getApiBase());
    }

    protected EmbeddingModel buildEmbeddingModel(ModelVo modelVo){
        EmbeddingModelBuilder builder = embeddingModelBuilderContext.getService(modelVo.getProvider(), () -> new StreamException("未找到匹配的模型构建器"));
        if (builder==null){
            throw new StreamException("未找到匹配的模型构建器");
        }
        return builder.build(modelVo.getCredential().getApiKey(),modelVo.getCredential().getApiBase());
    }

    protected VectorStore buildVectorStore(EmbeddingModel embeddingModel){
        return vectorStoreBuilder.build(embeddingModel);
    }
}
