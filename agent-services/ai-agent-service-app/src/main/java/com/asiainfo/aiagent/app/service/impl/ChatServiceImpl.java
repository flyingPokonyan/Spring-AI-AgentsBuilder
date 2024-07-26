package com.asiainfo.aiagent.app.service.impl;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import com.asiainfo.aiagent.app.constants.ChatSettings;
import com.asiainfo.aiagent.app.constants.PromptPart;
import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.app.domain.AppKnowledge;
import com.asiainfo.aiagent.app.domain.ChatSession;
import com.asiainfo.aiagent.app.domain.QuestionCategory;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageContext;
import com.asiainfo.aiagent.app.domain.dto.ChatMessageDto;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.enums.AppChatModel;
import com.asiainfo.aiagent.app.mapper.AppMapper;
import com.asiainfo.aiagent.app.mapper.ChatSessionMapper;
import com.asiainfo.aiagent.app.service.ChatService;
import com.asiainfo.aiagent.app.service.IAppKnowledgeService;
import com.asiainfo.aiagent.app.service.IAppService;
import com.asiainfo.aiagent.app.service.IQuestionCategoryService;
import com.asiainfo.aiagent.app.strategy.context.AppChatContext;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.common.core.exception.StreamException;
import com.asiainfo.aiagent.prompt.constants.ParamsConstants;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.joining;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private final AppChatContext appChatContext;

    private final ChatClient chatClient;

    private final IQuestionCategoryService qcService;

    private final ChatSessionMapper chatSessionMapper;

    private final IAppService appService;

    private final IAppKnowledgeService appKnowledgeService;

    private final String questionOptimizePrompt = """
            你是一个问题优化助手，你可以将用户的问题针对指定领域进行优化。
            你需要遵循以下要求：
            - 优化后的问题尽量简练，不要篡改原问题语义
            - 你只需回答优化后的问题，不需要解释，不需要出现除了问题内容以外的字样
            """;

    private static String classifyQuestionPrompt = "你是一个问题归类专家，你拥有强大的语义分析能力，擅长对问题进行归类。\n" +
            "你需要将用户的问题按照给定的已知分类列表进行分类，并按如下要求执行。\n" +
            "要求：\n" +
            "1.如果没有匹配到相关的分类只需回答'未知分类'\n" +
            "2.你只需回答给定已知分类的名称即可，不需要回答其他任何信息\n" +
            "3、回答结果必须和给定分类名称全字严格匹配\n" +
            "已知分类列表：\n";

    @Override
    public Flux<ChatMessageVo> streamChat(ChatMessageDto dto) {
        // todo 应用鉴权

        App app = appService.getBySessionId(dto.getSessionId());
        if (app == null) {
            log.error("应用不存在");
            return Flux.just(ChatMessageVo.builder().isEnd(true).content("应用不存在").build());
        }

        dto.setAppId(app.getId());
        App.KnowledgeStoreSetting knowledgeStoreSetting = app.getKnowledgeStoreSetting();

        // 获取当前应用所有问题分类
        List<QuestionCategory> categoryList = qcService.getByAppIds(List.of(dto.getAppId()));

        if (CollectionUtils.isEmpty(categoryList)) {
            log.error("当前应用未关联问题分类，请先添加问题分类");
            if (ChatSettings.DESGINATED_ANSWER.equals(knowledgeStoreSetting.getNoReferencesSetting().getStatus())) {

                return Flux.just(ChatMessageVo.builder().isEnd(true).content("当前应用暂无关联问题分类，请先添加问题分类").build());
            }
            dto.setPrompt(app.getDefaultPrompt());
        }
        // 问题优化
        if (EnableStatus.ENABLE.getCode().equals(app.getQuestionOptimize())){
            dto.setQuestion(questionOptimize(dto.getQuestion()));
        }

        // 调用大模型进行问题归类
        QuestionCategory category = null;
        if (!CollectionUtils.isEmpty(categoryList)) {
            category = classifyQuestion(categoryList, dto.getQuestion());

            if (category == null) {
                log.error("问题不在回答类型范围内");
                if (ChatSettings.DESGINATED_ANSWER.equals(knowledgeStoreSetting.getNoReferencesSetting().getStatus())) {
                    // todo 引导用户提问
                    return Flux.just(ChatMessageVo.builder()
                            .content(app.getKnowledgeStoreSetting().getNoReferencesSetting().getValue())
                            .isEnd(true).build());
                }
                dto.setPrompt(app.getDefaultPrompt());
            } else {
                dto.setPrompt(category.getPrompt());
            }
        }


        // 获取关联知识库id
        List<Long> knowledgeIds = appKnowledgeService.getByAppIds(List.of(dto.getAppId()))
                .stream().map(AppKnowledge::getKnowledgeId)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(knowledgeIds)) {
            log.error("应用: {} 未关联知识库", dto.getAppId());
            if (ChatSettings.DESGINATED_ANSWER.equals(knowledgeStoreSetting.getNoReferencesSetting().getStatus())) {
                // todo 跳过RAG直接提问大模型 OR 提示用户添加知识库
                return Flux.just(ChatMessageVo.builder().content("应用未关联知识库，请先添加知识库")
                        .isEnd(true).build());
            }
        }
        String strategy = category == null ? AppChatModel.NONE.name() : category.getChatModel();

        // 执行对应模式策略

        return appChatContext.getService(strategy,
                        () -> new StreamException("暂不支持" + strategy + "聊天模式"))
                .streamChat(ChatMessageContext.builder()
                        .promptTemplate(dto.getPrompt())
                        .category(category)
                        .chatId(IdWorker.getId())
                        .sessionId(dto.getSessionId().toString())
                        .question(dto.getQuestion())
                        .knowledgeIds(knowledgeIds)
                        .app(app)
                        .build());
    }



    @Override
    public String chatOpen(ChatMessageDto dto) {
        App app = appService.getById(dto.getAppId());
        Assert.notNull(app, "应用不存在");
        ChatSession chatSession = new ChatSession();
        chatSession.setAppId(app.getId());
        chatSession.setName(DateUtil.now() + "会话");

        chatSessionMapper.insert(chatSession);
        return chatSession.getId().toString();
    }

    private String questionOptimize(String question) {
        String resQuestion = chatClient.prompt()
                .user(questionOptimizePrompt + PromptPart.Q_PART.replace(PromptPart.QUESTION, question))
                .call().content();
        log.info("优化后问题：{}", resQuestion);
        return resQuestion;
    }

    private QuestionCategory classifyQuestion(List<QuestionCategory> categoryList, String question) {
        String categoryNameList = "- " + categoryList.stream().map(QuestionCategory::getName).collect(joining("\n- "));

        log.info("开始问题归类=====分类列表：{}", categoryNameList);

        Map<String, Object> variables = new HashMap<>();
        variables.put(ParamsConstants.QUESTION, question);

        SystemPromptTemplate template = new SystemPromptTemplate(classifyQuestionPrompt + categoryNameList + "\n问题：\n{question}");

        Prompt prompt = template.create(variables);

        String categoryName = chatClient.prompt()
                .system(prompt.getContents())
                .call().content();

        log.info("问题：{} 归类为：{}", question, categoryName);

        return CollectionUtil.findOne(categoryList, category -> categoryName.contains(category.getName()));
    }

    @Override
    public Flux<ChatMessageVo> simpleStreamChat(ChatMessageDto dto) {


        Assert.notEmpty(dto.getPrompt(), "提示词不能为空");
        Assert.notEmpty(dto.getQuestion(), "提示词不能为空");
        SystemPromptTemplate template = new SystemPromptTemplate(dto.getPrompt());

        Prompt prompt = template.create(Map.of(ParamsConstants.QUESTION, dto.getQuestion()));

        return chatClient.prompt()
                .system(prompt.getContents())
                .stream().content()

                .map(answer -> ChatMessageVo.builder()
                        .content(answer).build())
                .concatWith(Flux.just(ChatMessageVo.builder()
                        .content("").isEnd(true).build()));
    }


}
