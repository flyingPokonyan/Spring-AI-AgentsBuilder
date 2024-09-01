package com.asiainfo.aiagent.app.workflow;

import cn.hutool.core.collection.CollUtil;
import com.asiainfo.aiagent.app.workflow.chain.Chain;
import lombok.AllArgsConstructor;
import lombok.Data;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

@Data
public class NodeResult {

    private Map<String, Object> variable;

    private Map<String, Object> globalVariable;

    private Flux<String> answer;


    public NodeResult(Map<String, Object> variable, Map<String, Object> globalVariable, Flux<String> answer) {
        this.variable = new HashMap<>(variable);
        this.globalVariable = new HashMap<>(globalVariable);
        this.answer = answer;
    }

    public Boolean isAssertion() {
        return variable.containsKey("branch_id");
    }

    public void writeContext(ChainNode currentNode, Chain chain) {
        if (CollUtil.isNotEmpty(variable)) {
            currentNode.getContext().putAll(variable);
            if (answer != null) {
                chain.setAnswer(answer);
            }
            Long startTime =variable.get("start_time")==null?System.currentTimeMillis():(Long) variable.get("start_time");
            variable.put("run_time", System.currentTimeMillis() - startTime);
        }
        if (CollUtil.isNotEmpty(globalVariable)) {
            chain.getGlobalData().putAll(globalVariable);
        }

    }
}
