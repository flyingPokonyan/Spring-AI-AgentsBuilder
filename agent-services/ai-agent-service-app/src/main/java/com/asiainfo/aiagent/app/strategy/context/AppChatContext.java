package com.asiainfo.aiagent.app.strategy.context;


import com.asiainfo.aiagent.app.strategy.AppChatStrategy;
import com.asiainfo.aiagent.common.core.support.strategy.StrategyServiceContext;
import com.asiainfo.aiagent.knowledge.strategy.DocSplitStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

/**
 * doc split context
 *
 * @author Angus
 * @date 2024/06/26
 */
@Component
public class AppChatContext extends StrategyServiceContext<AppChatStrategy> {


    @Autowired
    public AppChatContext(List<AppChatStrategy> appChatStrategies) {
        super(appChatStrategies);
    }

    @Override
    protected Function<AppChatStrategy, String> serviceKey() {
        return s -> s.type().getKey();
    }
}
