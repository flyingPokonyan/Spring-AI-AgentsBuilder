package com.asiainfo.aiagent.app.workflow.node;

import com.asiainfo.aiagent.app.workflow.ChainNode;
import com.asiainfo.aiagent.app.workflow.NodeResult;
import com.asiainfo.aiagent.app.workflow.chain.Chain;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class FunctionNode extends ChainNode {


    public FunctionNode(String id, String type, String name, Map<String, Object> nodeData, Map<String, Object> context, Map<String, Object> properties, Map<String, Object> config) {
        super(id, type, name, nodeData, context, properties, config);
    }

    @Override
    public NodeResult execute(Chain chain) {
        log.info("workflow==> 开始执行 Function 节点 data: {}",nodeData);
        thisChain = chain;
        String code = (String) nodeData.get("code");
        String language = (String) nodeData.get("language");
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) nodeData.get("input_field_list");
        List<Map<String, Object>> params = fieldList.stream().map(field -> {
            String fieldName = (String) field.get("name");
            return Map.of(fieldName, convertValue(fieldName,field.get("value"), (String)field.get("type"),(Boolean)field.get("is_required"),(String)field.get("source")));
        }).collect(Collectors.toList());

        context.put("params",params);

        return new NodeResult(Map.of("result",""),Map.of(), null);
    }

    private Object convertValue(String fieldName, Object value, String type, Boolean isRequired,String source) {
        if (!isRequired && value == null){
            return null;
        }
        if ("reference".equals(source)){
            List<String> refList = (List<String>) value;
            // todo 类型校验
            return getRefField(refList).get(refList.get(1));
        }
        return value;
    }

    @Override
    public void validate(Chain chain) {

    }

    @Override
    public Map<String, Object> getDetails(Integer index) {
        HashMap<String, Object> map = new HashMap<>() {
            {
                put("params", context.get("params"));
                put("result",context.get("result"));
            }
        };
        map.putAll(commonDetails());
        return map;
    }
}
