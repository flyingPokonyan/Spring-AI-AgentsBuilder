package com.asiainfo.aiagent.app.strategy.common;

import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.strategy.AppChatStrategy;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import com.asiainfo.aiagent.prompt.constants.ParamsConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.util.CollectionUtils;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.joining;

@RequiredArgsConstructor
public abstract class PrecisionStrategyCommon implements AppChatStrategy {

    public static final Double DEFAULT_MAX_SCORE = 0.5;

    private final ChatClient chatClient;

    private final VectorStore vectorStore;

    private final StoreDocMapper storeDocMapper;

    private final IStoreDocSegService docSegService;

    @Override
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
        // todo 异步查询
        StoreDocVo doc = null;
        if (!CollectionUtils.isEmpty(documents)) {
            doc = storeDocMapper.selectVoById((Long) documents.get(0).getMetadata().get(DocSplitCommon.METADATA_PARENT_DOC_ID));
        }
        messageVo.setDoc(doc);
        List<String> blockIds = documents.stream().map(Document::getId).collect(Collectors.toList());

        List<Long> segIds = docSegService.getByBlockIds(blockIds).stream().map(StoreDocSeg::getId).collect(Collectors.toList());

        messageVo.setSegIdList(segIds);
        // 调用大模型生成回答
        return chatClient.prompt()
                .system(prompt)
                .stream()
                .content()
                .map(answer -> { messageVo.setContent(answer); return messageVo;});
    }

    protected abstract String buildPrompt(ChatMessageContext context);


}
