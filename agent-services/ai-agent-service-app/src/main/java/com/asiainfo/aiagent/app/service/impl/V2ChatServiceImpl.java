package com.asiainfo.aiagent.app.service.impl;


import com.asiainfo.aiagent.app.domain.dto.ChatMessageDto;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.service.ChatService;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import com.asiainfo.aiagent.prompt.constants.ParamsConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.AssistantPromptTemplate;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.joining;

@Service("v2ChatService")
@RequiredArgsConstructor
@Slf4j
public class V2ChatServiceImpl implements ChatService {


    private final ChatClient chatClient;

    private final OllamaEmbeddingModel embeddingModel;

    private final VectorStore embeddingStore;

    private final StoreDocMapper storeDocMapper;

    private final IStoreDocSegService docSegService;


    private static String selectPrompt = "你是一个专业的网络工程师，你精通思科和华为网络设备的各种告警信息。\n" +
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

    private static String dealPrompt = "你是一个专业的网络工程师，你精通思科和华为网络设备的各种告警的处理。\n" +
            "现在你需要按照以下给出的文档和要求回答问题\n" +
            "要求：\n" +
            "1、根据给定的文档内容按步骤来详细的回答问题\n" +
            "2、请保证答案与文档中的信息与格式一致。\n" +
            "3、请使用中文来回答。\n" +
            "文档：\n" +
            "{data}\n" +
            "问题：\n" +
            "{question}\n";


    private static String questionClassPrompt = "你是一个问题归类专家，你拥有强大的语义分析能力，擅长对问题进行归类。\n" +
            "你需要将用户的问题按照给定的已知分类列表进行分类，并按如下要求执行。\n" +
            "要求：\n" +
            "1.如果没有匹配到相关的分类只需回答'未知分类'\n" +
            "2.你只需回答给定已知分类的名称即可，不需要回答其他任何信息\n" +
            "已知分类列表：\n" +
            "- 告警意思查询或解析\n" +
            "- 告警处理方法\n" +
            "问题：\n" +
            "{question}";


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
    public Flux<ChatMessageVo> streamChat(ChatMessageDto dto) {

        log.info("question: {}", dto.getQuestion());
//        List<Double> embed = embeddingModel.embed(dto.getQuestion());

        String questionClass = classifyQuestion(dto.getQuestion());

        log.info("问题归类为：{}", questionClass);

        switch (questionClass) {
            case "告警意思查询或解析":
                return startRag(dto, selectPrompt);
            case "告警处理方法":
                return startRag(dto, dealPrompt);
            default:
                return Flux.just("我是一个智能告警助手，只负责回答告警相关问题！").map(s -> ChatMessageVo.builder()
                        .content(s).build());
        }

    }

    @Override
    public Flux<ChatMessageVo> simpleStreamChat(ChatMessageDto dto) {
        return startRag(dto, dto.getPrompt());
    }

    private Flux<ChatMessageVo> startRag(ChatMessageDto dto, String promptTemplate) {
        List<Document> documents =
                embeddingStore.similaritySearch(SearchRequest.query(dto.getQuestion())
                        .withSimilarityThreshold(0.5)
                        .withTopK(1));


        String information = documents.stream()
                .map(doc -> (String) doc.getMetadata().get("data"))
                .collect(joining(System.lineSeparator()));

        Map<String, Object> variables = new HashMap<>();
        variables.put(ParamsConstants.QUESTION, dto.getQuestion());
        variables.put(ParamsConstants.DATA, information);

        SystemPromptTemplate template = new SystemPromptTemplate(promptTemplate);

        Prompt prompt = template.create(variables);

        log.info("问题：{}", prompt.getContents());

        ChatMessageVo messageVo = new ChatMessageVo();
        StoreDocVo doc = null;

        // todo 异步查询
        if (!CollectionUtils.isEmpty(documents)) {
            doc = storeDocMapper.selectVoById((Long) documents.get(0).getMetadata().get(DocSplitCommon.METADATA_PARENT_DOC_ID));
        }
        messageVo.setDoc(doc);
        List<String> blockIds = documents.stream().map(Document::getId).collect(Collectors.toList());

        List<Long> segIds = docSegService.getByBlockIds(blockIds).stream().map(StoreDocSeg::getId).collect(Collectors.toList());

        messageVo.setSegIdList(segIds);

        return chatClient.prompt()
                .system(prompt.getContents())
                .stream().content().map(s -> {
            messageVo.setContent(s.replace("\n\n", "\n"));
            return messageVo;
        });
    }

    private String classifyQuestion(String question) {
        log.info("开始问题归类==========》");

        Map<String, Object> variables = new HashMap<>();
        variables.put(ParamsConstants.QUESTION, question);

        SystemPromptTemplate template = new SystemPromptTemplate(questionClassPrompt);

        Prompt prompt = template.create(variables);

        return chatClient.prompt()
                .system(prompt.getContents())
                .call().content();
    }
}
