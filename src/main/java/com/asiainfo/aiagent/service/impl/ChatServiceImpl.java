package com.asiainfo.aiagent.service.impl;


import com.asiainfo.aiagent.common.ConditionDTO;
import com.asiainfo.aiagent.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.AssistantPromptTemplate;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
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

    private final VectorStore embeddingStore;

//    @Value("${ai.agent.maxResults}")
//    private Integer maxResults;
//
//    @Value("${ai.agent.minScore}")
//    private Double minScore;

    private static final String docPrompt = "您是一个乐于助人的助手，与用户就一组文档中包含的主题进行对话。" +
            "使用“文档”部分中的信息提供准确的答案。" +
            "如果不确定或在“文档”部分找不到答案，只需说明您不知道答案，并且不要提及“文档”部分。\n" +
            "问题：\n" +
            "{question} \n" +
            "文档：\n" +
            "{data}";

    private static final String promptDefault = "已知信息：\n" +
            "{data}\n" +
            "回答要求：\n" +
            "- 请不要过度推理，尽量使用已知信息的原文来回答用户的问题。\n" +
            "- 如果你不知道答案，请回答“没有在知识库中查找到相关信息，建议咨询相关技术支持或参考官方文档进行操作”。\n" +
            "- 避免提及你是从已知信息中获得的知识。\n" +
            "- 请保证答案与已知信息中描述的一致。\n" +
            "- 请使用 Markdown 语法优化答案的格式。\n" +
            "- 已知信息中的图片、链接地址和脚本语言请直接返回。\n" +
            "- 请使用与问题相同的语言来回答。\n" +
            "问题：\n" +
            "{question}";

    @Override
    public String chat(ConditionDTO dto) {
        log.info("question: {}",dto.getQuestion());
//        List<Double> embed = embeddingModel.embed(dto.getQuestion());

        List<Document> documents = embeddingStore.similaritySearch(SearchRequest.query(dto.getQuestion()));

        String information = documents.stream().map(Document::getContent).collect(joining(System.lineSeparator()));



//        Map<String, Object> variables = new HashMap<>();
//        variables.put("question", dto.getQuestion());
//        variables.put("data", information);
//
//        AssistantPromptTemplate template = new AssistantPromptTemplate(promptDefault);
//
//        Prompt prompt = template.create(variables);
        var systemMessage = new SystemPromptTemplate(promptDefault)
                .createMessage(Map.of("data", information,"question",dto.getQuestion()));

//        var userMessage = new UserMessage(dto.getQuestion());

        var prompt = new Prompt(List.of(systemMessage));

        ChatResponse response = chatModel.call(prompt);

        log.info("问题：{}",prompt.getContents());

        return response.getResult().getOutput().getContent();
    }
}
