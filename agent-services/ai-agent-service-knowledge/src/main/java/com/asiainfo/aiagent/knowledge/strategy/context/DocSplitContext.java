package com.asiainfo.aiagent.knowledge.strategy.context;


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
public class DocSplitContext extends StrategyServiceContext<DocSplitStrategy> {


    @Autowired
    public DocSplitContext(List<DocSplitStrategy> docSplitStrategies) {
        super(docSplitStrategies);
    }

    @Override
    protected Function<DocSplitStrategy, String> serviceKey() {
        return s -> s.type().getKey();
    }
}
