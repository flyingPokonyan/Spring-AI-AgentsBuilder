package com.asiainfo.aiagent.service.impl;


import com.asiainfo.aiagent.common.ConditionDTO;
import com.asiainfo.aiagent.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.AssistantPromptTemplate;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.vectorstore.ElasticsearchVectorStore;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.joining;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private final ZhiPuAiChatModel chatModel;

    private final ZhiPuAiEmbeddingModel embeddingModel;

    private final ElasticsearchVectorStore embeddingStore;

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
//        List<Double> embed = embeddingModel.embed(dto.getQuestion());

        List<Document> documents = embeddingStore.similaritySearch(dto.getQuestion());

        String information = documents.stream().map(Document::getContent).collect(joining("\n\n"));

        log.info("匹配到知识库信息：{}",information);

        Map<String, Object> variables = new HashMap<>();
        variables.put("question", dto.getQuestion());
        variables.put("data", information);

        AssistantPromptTemplate template = new AssistantPromptTemplate(promptDefault);


        ChatResponse response = chatModel.call(template.create(variables));

        return "";
    }
}
