package com.asiainfo.aiagent.knowledge.strategy.context;

import com.asiainfo.aiagent.common.core.support.strategy.StrategyServiceContext;
import com.asiainfo.aiagent.knowledge.strategy.DocSearchStrategy;
import com.asiainfo.aiagent.knowledge.strategy.DocSplitStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

/**
 * doc search context
 *
 * @author Angus
 * @date 2024/07/17
 */
@Component
public class DocSearchContext extends StrategyServiceContext<DocSearchStrategy> {

    @Autowired
    public DocSearchContext(List<DocSearchStrategy> docSearchStrategies) {
        super(docSearchStrategies);
    }

    @Override
    protected Function<DocSearchStrategy, String> serviceKey() {
        return s -> s.type().getKey();
    }
}
