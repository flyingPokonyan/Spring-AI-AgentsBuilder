package com.asiainfo.aiagent.main.service.impl;


import com.asiainfo.aiagent.main.common.ConditionDTO;
import com.asiainfo.aiagent.main.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.prompt.AssistantPromptTemplate;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.joining;

@Service("v2ChatService")
@RequiredArgsConstructor
@Slf4j
public class V2ChatServiceImpl implements ChatService {


    private final OllamaChatModel chatModel;

    private final OllamaEmbeddingModel embeddingModel;

    private final VectorStore embeddingStore;

//    @Value("${ai.agent.maxResults}")
//    private Integer maxResults;
//
//    @Value("${ai.agent.minScore}")
//    private Double minScore;


    private static  String promptDefault = "已知信息：\n" +
            "{data}\n" +
            "回答要求：\n" +
            "- 如果已知信息中没有相关知识，请回答并且只能是“没有在知识库中查找到相关信息，建议咨询相关技术支持”。\n" +
            "- 请不要过度推理，尽量使用已知信息的原文来回答用户的问题。\n" +
            "- 请保证答案与已知信息中描述的一致。\n" +
            "- 请使用 Markdown 语法优化答案的格式。\n" +
            "- 已知信息中的图片、链接地址和脚本语言请直接返回。\n" +
            "- 请使用中文来回答。\n" +
            "问题：\n" +
            "{question} \n";




    @Override
    public String chat(ConditionDTO dto) {

        log.info("question: {}",dto.getQuestion());
//        List<Double> embed = embeddingModel.embed(dto.getQuestion());

        List<Document> documents =
                embeddingStore.similaritySearch(SearchRequest.query(dto.getQuestion())
                                .withSimilarityThreshold(0.6)
                .withTopK(1));


        String information = documents.stream()
                .map(Document::getContent)
                .collect(joining(System.lineSeparator()));

        Map<String, Object> variables = new HashMap<>();
        variables.put("question", dto.getQuestion());
        variables.put("data", information);

        AssistantPromptTemplate template = new AssistantPromptTemplate(promptDefault);

        Prompt prompt = template.create(variables);
//        var systemMessage = new SystemPromptTemplate(promptDefault)
//                .createMessage(Map.of("data", information,"question",dto.getQuestion()));
//
////        var userMessage = new UserMessage(dto.getQuestion());
//
//        var prompt = new Prompt(List.of(systemMessage));

        log.info("问题：{}",prompt.getContents());
        String answer = chatModel.call(prompt.getContents());
        if(answer.contains("没有在知识库")){
            return "没有在知识库中查找到相关信息，我是一个告警助手只负责回答告警相关问题";
        }
        return answer;

    }
}
