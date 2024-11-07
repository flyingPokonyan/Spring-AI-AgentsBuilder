package com.agents.builder.main.node;


import com.agents.builder.common.core.workflow.chain.Chain;
import com.agents.builder.common.core.workflow.node.ChainNode;
import com.agents.builder.common.core.workflow.node.NodeResult;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class FunctionLibNode extends ChainNode {


    public FunctionLibNode(String id, String type, String name, Map<String, Object> nodeData, Map<String, Object> context, Map<String, Object> properties, Map<String, Object> config) {
        super(id, type, name, nodeData, context, properties, config);
    }

    @Override
    public NodeResult execute(Chain chain) {
        log.info("workflow==> 开始执行 Function 节点 data: {}",nodeData);
        thisChain = chain;
        return null;
    }

    @Override
    public void validate(Chain chain) {

    }

    @Override
    public Map<String, Object> getDetails(Integer index) {
        return null;
    }
}
