package com.asiainfo.aiagent.app.workflow.node;

import com.asiainfo.aiagent.app.workflow.ChainNode;
import com.asiainfo.aiagent.app.workflow.NodeResult;
import com.asiainfo.aiagent.app.workflow.chain.Chain;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.core.utils.SpringUtils;
import com.asiainfo.aiagent.components.enums.ScriptLanguage;
import com.asiainfo.aiagent.components.script.ScriptExecutor;
import com.asiainfo.aiagent.components.script.context.ScriptExecutorContext;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class FunctionNode extends ChainNode {


    private static ScriptExecutorContext scriptExecutorContext = SpringUtils.getBean(ScriptExecutorContext.class);


    public FunctionNode(String id, String type, String name, Map<String, Object> nodeData, Map<String, Object> context, Map<String, Object> properties, Map<String, Object> config) {
        super(id, type, name, nodeData, context, properties, config);
    }

    @Override
    @SneakyThrows
    public NodeResult execute(Chain chain) {
        log.info("workflow==> 开始执行 Function 节点 data: {}", nodeData);
        thisChain = chain;
        long startTime = System.currentTimeMillis();
        String code = (String) nodeData.get("code");
        String language = (String) nodeData.get("language");
        List<Map<String, Object>> fieldList = (List<Map<String, Object>>) nodeData.get("input_field_list");
        Map<String, Object> params = fieldList.stream()
                .collect(Collectors.toMap(k -> (String) k.get("name"), v -> convertValue((String) v.get("name"), v.get("value"), (String) v.get("type"), (Boolean) v.get("is_required"), (String) v.get("source")), (e1, e2) -> e2));

        context.put("params", params);

        ScriptExecutor scriptExecutor = scriptExecutorContext.getService(Optional.ofNullable(language).orElse(ScriptLanguage.PYTHON.getKey()), () -> new ServiceException("暂不支持脚本语言" + language));
        scriptExecutor.compile(code);
        Object resultObj = scriptExecutor.execute(code, params);


        Object answer = null;

        if (!thisChain.hasNext()) {
            answer = resultObj;
        }

        // todo 结果解析

        return new NodeResult(Map.of("result", resultObj
                , "start_time", startTime), Map.of(), answer != null ? Flux.just(new ChatResponse(List.of(new Generation(answer.toString())))) : null);
    }

    private Object convertValue(String fieldName, Object value, String type, Boolean isRequired, String source) {
        if (!isRequired && value == null) {
            return null;
        }
        if ("reference".equals(source)) {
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
                put("result", context.get("result"));
                put("index", index);
            }
        };
        map.putAll(commonDetails());
        return map;
    }
}
