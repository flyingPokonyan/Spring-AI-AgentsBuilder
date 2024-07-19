//package com.asiainfo.llm.sdk.asiainfocloud;
//
//import com.alibaba.dashscope.embeddings.TextEmbeddingParam;
//
//import com.asiainfo.llm.sdk.asiainfocloud.api.AsiainfoCloudAiApi;
//import org.springframework.ai.document.Document;
//import org.springframework.ai.document.MetadataMode;
//import org.springframework.ai.embedding.*;
//import org.springframework.ai.model.ModelOptionsUtils;
//
//import java.util.List;
//
//public class AsiainfoCloudAiEmbeddingModel implements EmbeddingModel {
//    private final AsiainfoCloudAiApi asiainfoCloudAiApi;
//    private final MetadataMode metadataMode;
//    private final AsiainfoCloudAiEmbeddingOptions defaultOptions;
//
//    public AsiainfoCloudAiEmbeddingModel(AsiainfoCloudAiApi asiainfoCloudAiApi, AsiainfoCloudAiEmbeddingOptions defaultOptions) {
//        this.asiainfoCloudAiApi = asiainfoCloudAiApi;
//        this.defaultOptions = defaultOptions;
//        metadataMode = MetadataMode.EMBED;
//    }
//
//    public AsiainfoCloudAiEmbeddingModel(AsiainfoCloudAiApi asiainfoCloudAiApi, MetadataMode metadataMode, AsiainfoCloudAiEmbeddingOptions defaultOptions) {
//        this.asiainfoCloudAiApi = asiainfoCloudAiApi;
//        this.metadataMode = metadataMode;
//        this.defaultOptions = defaultOptions;
//    }
//
//    @Override
//    public EmbeddingResponse call(EmbeddingRequest request) {
//        AsiainfoCloudAiEmbeddingOptions options = new AsiainfoCloudAiEmbeddingOptions();
//        if (defaultOptions != null) {
//            options = ModelOptionsUtils.merge(defaultOptions, options, AsiainfoCloudAiEmbeddingOptions.class);
//        }
//        if (request.getOptions() != null) {
//            options = ModelOptionsUtils.merge(request.getOptions(), options, AsiainfoCloudAiEmbeddingOptions.class);
//        }
//        var embeddingParam = TextEmbeddingParam.builder().model(options.getModel())
//                .texts(request.getInstructions()).build();
//        var textEmbeddingResult = asiainfoCloudAiApi.embedding(embeddingParam);
//        List<Embedding> embeddings = textEmbeddingResult.getOutput().getEmbeddings().stream().map(e -> new Embedding(e.getEmbedding(), e.getTextIndex()))
//                .toList();
//        var metadata = new EmbeddingResponseMetadata();
//        metadata.put("totalTokens", textEmbeddingResult.getUsage().getTotalTokens());
//        return new EmbeddingResponse(embeddings, metadata);
//    }
//
//    @Override
//    public List<Double> embed(Document document) {
//        return this.embed(document.getFormattedContent(this.metadataMode));
//    }
//
//}
