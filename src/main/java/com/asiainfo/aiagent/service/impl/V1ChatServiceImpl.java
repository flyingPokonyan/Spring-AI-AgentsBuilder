package com.asiainfo.aiagent.service.impl;


import com.asiainfo.aiagent.common.ConditionDTO;
import com.asiainfo.aiagent.service.ChatService;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.joining;

@Service("v1ChatService")
@RequiredArgsConstructor
@Slf4j
public class V1ChatServiceImpl implements ChatService {

    private final EmbeddingModel embeddingModel;

    private final EmbeddingStore embeddingStore;

    private final ChatLanguageModel chatLanguageModel;

    @Value("${ai.agent.maxResults}")
    private Integer maxResults;

    @Value("${ai.agent.minScore}")
    private Double minScore;

    private static final String promptDefault = "已知信息：\n" +
            "{{data}}\n" +
            "回答要求：\n" +
            "- 请不要过度推理，尽量使用已知信息的原文来回答用户的问题。\n" +
            "- 如果你不知道答案，请回答“没有在知识库中查找到相关信息，建议咨询相关技术支持或参考官方文档进行操作”。\n" +
            "- 避免提及你是从已知信息中获得的知识。\n" +
            "- 请保证答案与已知信息中描述的一致。\n" +
            "- 请使用 Markdown 语法优化答案的格式。\n" +
            "- 已知信息中的图片、链接地址和脚本语言请直接返回。\n" +
            "- 请使用与问题相同的语言来回答。\n" +
            "问题：\n" +
            "{{question}}";

    @Override
    public String chat(ConditionDTO dto) {

        log.info("question: {}",dto.getQuestion());
        Embedding questionEmbedding = embeddingModel.embed(dto.getQuestion()).content();

        EmbeddingSearchRequest searchRequest = new EmbeddingSearchRequest(questionEmbedding, maxResults, minScore, null);

        List<EmbeddingMatch> matchList = embeddingStore.search(searchRequest).matches();

        String information = matchList.stream()
                .map(match -> {
                    TextSegment embedded = (TextSegment) match.embedded();
                    return embedded.text();
                })
                .collect(joining("\n\n"));

        log.info("匹配到知识库信息：{}",information);

        PromptTemplate promptTemplate = PromptTemplate.from(StringUtils.hasText(dto.getPromptTemplate())?dto.getPromptTemplate():promptDefault);

        Map<String, Object> variables = new HashMap<>();
        variables.put("question", dto.getQuestion());
        variables.put("data", information);

        Prompt prompt = promptTemplate.apply(variables);

        AiMessage content = chatLanguageModel.generate(prompt.toUserMessage()).content();
        return content.text();
    }
}
