package com.agents.builder.common.core.workflow.chain;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import com.agents.builder.common.core.workflow.LfEdge;
import com.agents.builder.common.core.workflow.enums.ChainNodeStatus;
import com.agents.builder.common.core.workflow.enums.ChainStatus;
import com.agents.builder.common.core.workflow.enums.NodeType;
import com.agents.builder.common.core.workflow.node.ChainNode;
import com.agents.builder.common.core.workflow.node.NodeResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class Chain {

    protected final List<ChainNode> nodes;

    protected final List<LfEdge> edges;

    protected final List<ChainNode> nodeContext;

    protected final Map<String,Object> globalData;

    protected ChainStatus status = ChainStatus.READY;

    protected Flux<ChatResponse> streamResponse = Flux.just();

    protected ChainNode currentNode;

    protected NodeResult currentResult;

    protected NodeResult lastResult;


    public Chain execute() {
        while (hasNext()){
            currentNode = getNextNode();
            // 添加已执行节点到context
            nodeContext.add(currentNode);

            try {
                currentResult = currentNode.execute(this);
            } catch (Exception e) {
                log.error("节点：{} 执行异常", currentNode.getName(),e);
                currentNode.setNodeStatus(ChainNodeStatus.ERROR);
                currentNode.setErrorMessage(ExceptionUtil.getMessage(e));
                status = ChainStatus.ERROR;

                streamResponse = Flux.just(new ChatResponse(List.of(new Generation("节点："+ currentNode.getName()+" 执行发生异常"))));
                return this;
            }
            currentNode.setNodeStatus(ChainNodeStatus.SUCCESS);

            lastResult = currentResult;

            currentResult.writeContext(currentNode,this);

        }
        return this;
    }

    private ChainNode getNextNode() {
        if (currentNode==null){
            return getStartNode();
        }
        if (currentResult != null && currentResult.isAssertion()){
            for (LfEdge edge : this.edges) {
                if (edge.getSourceNodeId().equals(currentNode.getId())&&
                        (edge.getSourceNodeId() + "_" +(String) currentResult.getVariable().get("branch_id")+"_right").equals(edge.getSourceAnchorId())
                ){
                    return getNodeById(edge.getTargetNodeId());
                }
            }
        }else {
            for (LfEdge edge : this.edges) {
                if (edge.getSourceNodeId().equals(currentNode.getId())){
                    return getNodeById(edge.getTargetNodeId());
                }
            }
        }
        return null;
    }

    public ChainNode getNodeById(String targetNodeId) {
        return CollectionUtil.findOne(nodes, node -> targetNodeId.equals(node.getId()));
    }

    public Boolean isEnd(){
        for (LfEdge edge : this.edges) {
            if (edge.getSourceNodeId().equals(currentNode.getId())){
                return false;
            }
        }
        return true;
    }

    public Boolean hasNext() {
        if (currentNode == null ){
            if (getStartNode() != null)return true;
        }else {
            if (currentResult != null && currentResult.isAssertion()){
                for (LfEdge edge : this.edges) {
                    if (edge.getSourceNodeId().equals(currentNode.getId())&&
                            (edge.getSourceNodeId() + "_" +(String) currentResult.getVariable().get("branch_id")+"_right").equals(edge.getSourceAnchorId())
                    ){
                        return true;
                    }
                }
            }else {
                for (LfEdge edge : this.edges) {
                    if (edge.getSourceNodeId().equals(currentNode.getId())){
                        return true;
                    }
                }
            }
        }
        return false;
    }

    protected ChainNode getStartNode() {
        return CollectionUtil.findOne(nodes, node -> NodeType.START.getKey().equals(node.getType()));
    }

    public boolean isResult() {
        if (this.currentNode != null && this.currentNode.getNodeData() != null) {
            Map<String, Object> nodeParams = this.currentNode.getNodeData();
            return (Boolean) nodeParams.getOrDefault("is_result", !hasNext());
        }
        return false;
    }

    public List<ChainNode> getNodes() {
        return nodes;
    }

    public List<LfEdge> getEdges() {
        return edges;
    }

    public List<ChainNode> getNodeContext() {
        return nodeContext;
    }

    public Map<String, Object> getGlobalData() {
        return globalData;
    }

    public ChainStatus getStatus() {
        return status;
    }

    public Flux<ChatResponse> getStreamResponse() {
        return streamResponse;
    }

    public ChainNode getCurrentNode() {
        return currentNode;
    }

    public NodeResult getCurrentResult() {
        return currentResult;
    }

    public NodeResult getLastResult() {
        return lastResult;
    }


    public void setStreamResponse(Flux<ChatResponse> streamResponse) {
        this.streamResponse = streamResponse;
    }
}
