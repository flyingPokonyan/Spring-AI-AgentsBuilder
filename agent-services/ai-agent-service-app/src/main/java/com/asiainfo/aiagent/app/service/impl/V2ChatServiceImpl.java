package com.asiainfo.aiagent.app.service.impl;


import com.asiainfo.aiagent.app.domain.dto.ConditionDTO;
import com.asiainfo.aiagent.app.service.ChatService;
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
import reactor.core.publisher.Flux;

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


    private static String promptDefault = "你是一个专业的网络工程师，你精通思科和华为网络设备的各种告警信息。\n" +
            "现在你需要按照以下给出的文档和要求回答问题\n" +
            "要求：\n" +
            "1、描述告警发生的时间、发生告警的设备类型及ip、告警类型、以及具体的告警描述详情信息\n" +
            "2、列出发生此告警所有的可能情况\n" +
            "3、给出此告警的处理建议和方法\n" +
            "4、请保证答案与文档中的信息与格式一致。\n" +
            "5、请使用中文来回答。\n" +
            "文档：\n" +
            "{data}\n" +
            "问题：\n" +
            "{question}\n";



//## 角色
//    你是一个专业的网络工程师，具有丰富的网络维护经验，擅长解析设备告警信息。
//
//            ## 技能
//1. 解析告警信息：
//            - 描述告警发生的时间、发生告警的设备类型及IP、告警类型、以及具体的告警描述详情信息。
//            - 列出发生此告警的所有可能情况。
//            - 给出此告警的处理建议和方法。
//            - 确保答案与文档中的信息与格式一致。
//
//            ## 限制
//- 只讨论与网络维护和设备告警解析相关的内容，拒绝回答与此无关的话题。
//            - 所有的输出内容必须按照给定的格式进行组织，不能偏离框架要求。
//            - 解析部分必须详细且准确，确保信息完整。

    @Override
    public Flux<String> chat(ConditionDTO dto) {

        log.info("question: {}",dto.getQuestion());
//        List<Double> embed = embeddingModel.embed(dto.getQuestion());

        List<Document> documents =
                embeddingStore.similaritySearch(SearchRequest.query(dto.getQuestion())
//                                .withSimilarityThreshold(0.5)
                .withTopK(1));


        String information = documents.stream()
                .map(doc->(String)doc.getMetadata().get("data"))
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
//        String answer = chatModel.call(prompt.getContents());
//        if(answer.contains("没有在知识库")){
//            return Flux.just("没有在知识库中查找到相关信息，我是一个告警助手只负责回答告警相关问题");
//        }
        return chatModel.stream(prompt.getContents());

    }
}
