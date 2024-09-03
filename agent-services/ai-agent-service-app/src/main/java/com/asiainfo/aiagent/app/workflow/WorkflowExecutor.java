package com.asiainfo.aiagent.app.workflow;

import com.asiainfo.aiagent.app.workflow.chain.Chain;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class WorkflowExecutor {

    public ChainResult execute(Map<String, Object> globalData, LogicFlow logicFlow) {

        List<ChainNode> chainNodes = NodeConverter.toChainNodes(logicFlow.getNodes());

        Chain chain = new Chain(chainNodes, logicFlow.getEdges(), new ArrayList<ChainNode>(), new HashMap<>(globalData)).execute();

        return new ChainResult(chain.getNodeContext(),chain.getGlobalData(),chain.getStatus(),chain.getStreamResponse());
    }
}
