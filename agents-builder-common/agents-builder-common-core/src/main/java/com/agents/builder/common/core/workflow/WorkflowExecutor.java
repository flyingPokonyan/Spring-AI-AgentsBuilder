package com.agents.builder.common.core.workflow;


import com.agents.builder.common.core.workflow.chain.Chain;
import com.agents.builder.common.core.workflow.chain.ChainResult;
import com.agents.builder.common.core.workflow.node.ChainNode;
import com.agents.builder.common.core.workflow.node.NodeConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class WorkflowExecutor {

    private final NodeConverter nodeConverter;

    public ChainResult execute(Map<String, Object> globalData, LogicFlow logicFlow) {

        List<ChainNode> chainNodes = nodeConverter.lfToChainNodes(logicFlow.getNodes());

        Chain chain = new Chain(chainNodes, logicFlow.getEdges(), new ArrayList<ChainNode>(), new HashMap<>(globalData)).execute(null);

        return new ChainResult(chain.getNodeContext(), chain.getGlobalData(), chain.getStatus(), chain.getStreamResponse());
    }
}
