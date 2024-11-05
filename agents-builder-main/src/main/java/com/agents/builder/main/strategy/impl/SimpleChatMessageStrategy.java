package com.agents.builder.main.strategy.impl;

import cn.hutool.core.collection.CollUtil;
import com.agents.builder.common.core.enums.StrStatus;
import com.agents.builder.main.constants.ChatConstants;
import com.agents.builder.main.domain.ChatMessage;
import com.agents.builder.main.domain.vo.ApplicationVo;
import com.agents.builder.main.domain.vo.ChatMessageVo;
import com.agents.builder.main.domain.vo.ModelVo;
import com.agents.builder.main.domain.vo.ParagraphVo;
import com.agents.builder.main.enums.AppType;
import com.agents.builder.main.strategy.common.ChatMessageCommon;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SimpleChatMessageStrategy extends ChatMessageCommon {
    @Override
    public Flux<ChatMessageVo> streamChat(ChatMessage chatMessage) {
        ApplicationVo app = chatMessage.getApp();

        if (app.getModelId()==null){
            return Flux.just(ChatMessageVo.builder()
                            .chatId(chatMessage.getChatId())
                            .content("请先配置模型")
                            .isEnd(true)
                    .build());
        }

        ModelVo modelVo = modelService.queryById(app.getModelId());

        if (modelVo==null || !StrStatus.SUCCESS.getKey().equals(modelVo.getStatus())){
            return Flux.just(ChatMessageVo.builder()
                    .chatId(chatMessage.getChatId())
                    .content("模型不可用或不存在")
                    .isEnd(true)
                    .build());
        }

        ChatModel chatModel = buildChatModel(modelVo);

        this.chatClient = ChatClient.builder(chatModel)
                .defaultOptions(app.getModelParamsSetting().getChatOptions()).build();


        if (app.getProblemOptimization()){
            // 问题优化
            chatMessage.setOptimizedProblem(problemOptimize(chatMessage.getMessage(),app.getProblemOptimizationPrompt()));
        }
        List<ParagraphVo> similarityDocList = null;
        if (CollUtil.isNotEmpty(app.getDatasetIdList())){
            similarityDocList = getSimilarityDoc(Optional.ofNullable(chatMessage.getOptimizedProblem()).orElse(chatMessage.getMessage()),app.getDatasetIdList(),app.getDatasetSetting());
            chatMessage.setDocumentList(similarityDocList);
        }

        ChatClient.ChatClientRequestSpec chatClientRequest = chatClient.prompt()
                .system(app.getModelSetting().getSystem())
                .advisors(advisorSpec->{
                    advisorSpec.params(getBaseParams(chatMessage));
                });

        if (CollUtil.isEmpty(app.getDatasetIdList()) ||  similarityDocList== null){
            // 没有相关知识库文档
            if (ChatConstants.DESGINATED_ANSWER.equals(app.getDatasetSetting().getNoReferencesSetting().getStatus())){
                // 指定回复
                return Flux.just(ChatMessageVo.builder()
                        .chatId(chatMessage.getChatId())
                        .content(app.getDatasetSetting().getNoReferencesSetting().getValue())
                        .isEnd(true)
                        .build());
            }
            // 继续向AI提问
            return chatClientRequest
                    .user(setPromptParams(app.getModelSetting().getNoReferencesPrompt(),chatMessage.getMessage(),""))
                    .stream().content()
                    .map(answer -> ChatMessageVo.builder()
                            .chatId(chatMessage.getChatId())
                            .content(answer)
                            .isEnd(false).build())
                    .concatWith(Flux.just(ChatMessageVo.builder()
                            .content("")
                            .chatId(chatMessage.getChatId())
                            .isEnd(true).build()));
        }

        String data = similarityDocList.stream().map(ParagraphVo::getContent).collect(Collectors.joining(System.lineSeparator()));

        return chatClientRequest
                .user(setPromptParams(app.getModelSetting().getPrompt(),chatMessage.getMessage(),data))
                .stream().content()
                .map(answer -> ChatMessageVo.builder()
                        .chatId(chatMessage.getChatId())
                        .content(answer)
                        .isEnd(false).build())
                .concatWith(Flux.just(ChatMessageVo.builder()
                        .content("")
                        .chatId(chatMessage.getChatId())
                        .isEnd(true).build()));
    }




    @Override
    public AppType type() {
        return AppType.SIMPLE;
    }
}
