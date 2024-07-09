package com.asiainfo.aiagent.app.service.impl;


import cn.hutool.core.collection.CollectionUtil;
import com.asiainfo.aiagent.app.domain.QuestionCategory;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageDto;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.service.ChatService;
import com.asiainfo.aiagent.app.service.IQuestionCategoryService;
import com.asiainfo.aiagent.app.strategy.context.AppChatContext;
import com.asiainfo.aiagent.common.core.exception.StreamException;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSplitCommon;
import com.asiainfo.aiagent.prompt.constants.ParamsConstants;
import com.asiainfo.aiagent.prompt.domain.PromptTemplate;
import com.asiainfo.aiagent.prompt.mapper.PromptTemplateMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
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

import static com.asiainfo.aiagent.knowledge.constants.DocMetaData.METADATA_PARENT_DOC_ID;
import static java.util.stream.Collectors.joining;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private final AppChatContext appChatContext;

    private final ChatClient chatClient;

    private final VectorStore embeddingStore;

    private final StoreDocMapper storeDocMapper;

    private final IStoreDocSegService docSegService;

    private final IQuestionCategoryService qcService;

    private final PromptTemplateMapper promptTemplateMapper;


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

    private static String classifyQuestionPrompt = "你是一个问题归类专家，你拥有强大的语义分析能力，擅长对问题进行归类。\n" +
            "你需要将用户的问题按照给定的已知分类列表进行分类，并按如下要求执行。\n" +
            "要求：\n" +
            "1.如果没有匹配到相关的分类只需回答'未知分类'\n" +
            "2.你只需回答给定已知分类的名称即可，不需要回答其他任何信息\n" +
            "3、回答结果必须和给定分类名称全字严格匹配\n" +
            "已知分类列表：\n";

    @Override
    public Flux<ChatMessageVo> streamChat1(ChatMessageDto dto) {
        // 获取当前应用所有问题分类
        List<QuestionCategory> categoryList = qcService.getByAppId(dto.getAppId());

        if (CollectionUtils.isEmpty(categoryList)){
            return Flux.just(ChatMessageVo.builder().content("当前应用暂无关联问题分类，请先添加问题分类").build());
        }
        // 调用大模型进行问题归类

        QuestionCategory category = classifyQuestion(categoryList,dto.getQuestion());

        if ("未知分类".equals(category.getName().trim())){
            return Flux.just(ChatMessageVo.builder().content("问题不在回答范围内").build());
        }
        // 根据归类名称查询数据库，获取分类对应聊天模式/以及对应提示词模版
        PromptTemplate promptTemplate = promptTemplateMapper.selectById(category.getPromptId());

        if (promptTemplate == null){
            return Flux.just(ChatMessageVo.builder().content("当前分类未关联聊天模版，请先添加聊天模版").build());
        }

        // 执行对应模式策略
        try {
            return appChatContext.getService(category.getChatModel(),
                    ()->new StreamException("暂不支持"+category.getChatModel()+"聊天模式"))
                    .streamChat(ChatMessageContext.builder()
                            .promptTemplate(promptTemplate)
                            .question(dto.getQuestion())
                            .build());
        } catch (StreamException e) {
            return Flux.just(ChatMessageVo.builder().content(e.getMessage()).build());
        }catch (Exception e){
            return Flux.just(ChatMessageVo.builder().content("系统异常，请稍后重试").build());
        }
    }

    private QuestionCategory classifyQuestion(List<QuestionCategory> categoryList, String question) {
        String categoryNameList =  "- " + categoryList.stream().map(QuestionCategory::getName).collect(joining("\n- "));

        log.info("开始问题归类=====分类列表：{}",categoryNameList);

        Map<String, Object> variables = new HashMap<>();
        variables.put(ParamsConstants.QUESTION, question);

        SystemPromptTemplate template = new SystemPromptTemplate(classifyQuestionPrompt + categoryNameList +  "问题：\n{question}");

        Prompt prompt = template.create(variables);

        String categoryName = chatClient.prompt()
                .system(prompt.getContents())
                .call().content();

        log.info("问题：{} 归类为：{}",question,categoryName);

        return CollectionUtil.findOne(categoryList, category -> categoryName.contains(category.getName()));
    }


    @Override
    public Flux<ChatMessageVo> streamChat(ChatMessageDto dto) {

        log.info("question: {}", dto.getQuestion());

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
            doc = storeDocMapper.selectVoById((Long) documents.get(0).getMetadata().get(METADATA_PARENT_DOC_ID));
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
