package com.agents.builder.main.util;

import com.agents.builder.common.core.workflow.LfNode;
import com.agents.builder.common.core.workflow.enums.NodeType;
import com.agents.builder.common.core.workflow.node.ChainNode;
import com.agents.builder.common.core.workflow.node.NodeConverter;
import com.agents.builder.main.node.*;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ServiceNodeConverter implements NodeConverter {
    @Override
    public List<ChainNode> lfToChainNodes(List<LfNode> nodes) {
        return nodes.stream()
                .map(node -> generateChainNode(node))
                .collect(Collectors.toList());
    }

    private static ChainNode generateChainNode(LfNode node) {
        String id = node.getId();
        Map<String, Object> properties = node.getProperties();
        String type = node.getType();
        String name = (String) properties.get("stepName");
        Map<String, Object> nodeData = (Map<String, Object>) properties.get("node_data");
        Map<String, Object> config = (Map<String, Object>) properties.get("config");
        NodeType nodeType = NodeType.getByKey(node.getType());
        if (nodeType == null){
            throw new IllegalStateException("不支持的节点类型: " + type);
        }
        if (NodeType.BASE.equals(nodeType)){
            return new StartNode(NodeType.BASE.getKey(),type,name,nodeData,new HashMap<>(),properties,config);
        }
        switch(nodeType) {
            case START:
                return new StartNode(id,type,name,nodeData,new HashMap<>(),properties,config);
            case AI_CHAT:
                return new AgentNode(id,type,name,nodeData,new HashMap<>(),properties,config);
            case CONDITION:
                return new ConditionNode(id,type,name,nodeData,new HashMap<>(),properties,config);
            case QUESTION:
                return new QuestionNode(id,type,name,nodeData,new HashMap<>(),properties,config);
            case REPLY:
                return new DirectReplyNode(id,type,name,nodeData,new HashMap<>(),properties,config);
            case SEARCH_KNOWLEDGE:
                return new DatasetSearchNode(id,type,name,nodeData,new HashMap<>(),properties,config);
            case FUNCTION:
                return new FunctionNode(id,type,name,nodeData,new HashMap<>(),properties,config);
            case API:
                return new ApiNode(id,type,name,nodeData,new HashMap<>(),properties,config);
            default:
                throw new IllegalStateException("不支持的节点类型: " + nodeType);
        }
    }
}
