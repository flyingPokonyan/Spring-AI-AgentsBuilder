package com.asiainfo.aiagent.components.script.context;

import com.asiainfo.aiagent.common.core.support.strategy.StrategyServiceContext;
import com.asiainfo.aiagent.components.script.ScriptExecutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

@Component
public class ScriptExecutorContext extends StrategyServiceContext<ScriptExecutor> {

    @Autowired
    public ScriptExecutorContext(List<ScriptExecutor> scriptExecutors) {
        super(scriptExecutors);
    }

    @Override
    protected Function<ScriptExecutor, String> serviceKey() {
        return s -> s.type().getKey();
    }
}
