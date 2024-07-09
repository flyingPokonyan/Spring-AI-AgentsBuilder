package com.asiainfo.aiagent.app.strategy.common;

import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.strategy.AppChatStrategy;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.ai.autoconfigure.ollama.OllamaChatProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.CollectionUtils;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.METADATA_PARENT_DOC_ID;
import static java.util.stream.Collectors.joining;

@RequiredArgsConstructor
public abstract class PrecisionStrategyCommon implements AppChatStrategy {

    public static final Double DEFAULT_MAX_SCORE = 0.5;

    public static final Float DEFAULT_TEMPERATURE = 0.0f;

    private final ChatClient chatClient;

    private final VectorStore vectorStore;

    private final StoreDocMapper storeDocMapper;

    private final IStoreDocSegService docSegService;

    private final OllamaChatProperties properties;

    private final ThreadPoolTaskExecutor taskExecutor;

    @Override
    @SneakyThrows
    public Flux<ChatMessageVo> streamChat(ChatMessageContext context) {
        // 根据分数限制取出相似度最高的1个文本块
        List<Document> documents = vectorStore.similaritySearch(SearchRequest.query(context.getQuestion())
                .withTopK(1)
                .withSimilarityThreshold(DEFAULT_MAX_SCORE));
        String relatedDoc = documents.stream()
                .map(doc -> (String) doc.getMetadata().get("data"))
                .collect(joining(System.lineSeparator()));
        context.setRelatedDoc(relatedDoc);
        // 提示词构建
        String prompt = buildPrompt(context);

        ChatMessageVo messageVo = new ChatMessageVo();

        CompletableFuture<StoreDocVo> docFuture = CompletableFuture.supplyAsync(() -> {
            if (!CollectionUtils.isEmpty(documents)) {
                return storeDocMapper.selectVoById((Long) documents.get(0).getMetadata().get(METADATA_PARENT_DOC_ID));
            }
            return null;
        }, taskExecutor);

        CompletableFuture<List<Long>> segIdsFuture = CompletableFuture.supplyAsync(() -> {
            List<String> blockIds = documents.stream().map(Document::getId).collect(Collectors.toList());

            return docSegService.getByBlockIds(blockIds).stream().map(StoreDocSeg::getId).collect(Collectors.toList());
        }, taskExecutor);

        OllamaOptions options = properties.getOptions();
        options.withTemperature(DEFAULT_TEMPERATURE);
        // 调用大模型生成回答
        Flux<String> content = chatClient.prompt()
                .system(prompt).options(options)
                .stream()
                .content();

        messageVo.setDoc(docFuture.get());

        messageVo.setSegIdList(segIdsFuture.get());

        return content.map(answer -> {
            messageVo.setContent(answer);
            return messageVo;
        });
    }

    protected abstract String buildPrompt(ChatMessageContext context);


}
