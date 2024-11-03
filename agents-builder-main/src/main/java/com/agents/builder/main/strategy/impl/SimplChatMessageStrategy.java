package com.agents.builder.main.strategy.impl;

import cn.hutool.core.collection.CollUtil;
import com.agents.builder.main.domain.Application;
import com.agents.builder.main.domain.ChatMessage;
import com.agents.builder.main.domain.vo.ApplicationVo;
import com.agents.builder.main.domain.vo.ChatMessageVo;
import com.agents.builder.main.enums.AppType;
import com.agents.builder.main.strategy.common.ChatMessageCommon;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Optional;

@Service
public class SimplChatMessageStrategy extends ChatMessageCommon {
    @Override
    public Flux<ChatMessageVo> streamChat(ChatMessage chatMessage) {
        ApplicationVo app = chatMessage.getApp();
        if (app.getProblemOptimization()){
            // 问题优化
            chatMessage.setOptimizedProblem(problemOptimize(chatMessage.getMessage(),app.getProblemOptimizationPrompt()));
        }
        List similarityDocList = null;
        if (CollUtil.isNotEmpty(app.getDatasetIdList())){
            similarityDocList = getSimilarityDoc(Optional.ofNullable(chatMessage.getOptimizedProblem()).orElse(chatMessage.getMessage()),app.getDatasetIdList(),app.getDatasetSetting());
        }

        if (CollUtil.isEmpty(app.getDatasetIdList()) &&  similarityDocList== null){

        }

        return null;
    }




    @Override
    public AppType type() {
        return AppType.SIMPLE;
    }
}
