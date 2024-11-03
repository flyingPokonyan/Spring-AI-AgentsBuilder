package com.agents.builder.main.strategy.common;

import com.agents.builder.main.domain.Application;
import com.agents.builder.main.strategy.ChatMessageStrategy;

import java.util.List;

public abstract class ChatMessageCommon implements ChatMessageStrategy {

    protected String problemOptimize(String message,String prompt) {
        return null;
    }

    protected List getSimilarityDoc(String orElse, List<Long> datasetIdList, Application.DatasetSetting datasetSetting) {
        return null;
    }
}
