package com.asiainfo.aiagent.app.workflow.compare;

import com.asiainfo.aiagent.app.strategy.AppChatStrategy;
import com.asiainfo.aiagent.common.core.support.strategy.StrategyServiceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

@Component
public class CompareContext  extends StrategyServiceContext<Compare> {

    @Autowired
    public CompareContext(List<Compare> compares) {
        super(compares);
    }

    @Override
    protected Function<Compare, String> serviceKey() {
        return s -> s.type().getKey();
    }
}
