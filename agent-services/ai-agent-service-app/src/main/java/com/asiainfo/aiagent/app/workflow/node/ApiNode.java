package com.asiainfo.aiagent.app.workflow.node;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.asiainfo.aiagent.app.workflow.ChainException;
import com.asiainfo.aiagent.app.workflow.ChainNode;
import com.asiainfo.aiagent.app.workflow.NodeResult;
import com.asiainfo.aiagent.app.workflow.chain.Chain;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class ApiNode extends ChainNode {


    private static final int DEFAULT_TIMEOUT = 5000;

    public ApiNode(String id, String type, String name, Map<String, Object> nodeData, Map<String, Object> context, Map<String, Object> properties, Map<String, Object> config) {
        super(id, type, name, nodeData, context, properties, config);
    }

    @Override
    public NodeResult execute(Chain chain) {
        log.info("workflow==> 开始执行 Api 节点 data: {}",nodeData);
        thisChain = chain;
        long startTime = System.currentTimeMillis();
        String method = (String) nodeData.get("method");
        String url = (String) nodeData.get("url");
        Integer timeout = (Integer) nodeData.get("timeout");

        Map<String, Object> params = handleParams(nodeData.get("params"));
        Map<String, String> headers = handleHeaders(nodeData.get("headers"));
        String resultStr = null;

        switch (method){
            case "GET":
                resultStr = HttpRequest.get(url)
                        .form(params)
                        .timeout(Optional.ofNullable(timeout).orElse(DEFAULT_TIMEOUT))
                        .addHeaders(headers)
                        .execute()
                        .body();
                break;
            case "POST":
                resultStr = HttpRequest.post(url)
                        .body(JSON.toJSONString(params))
                        .timeout(Optional.ofNullable(timeout).orElse(DEFAULT_TIMEOUT))
                        .addHeaders(headers)
                        .execute()
                        .body();
                break;
            default:
                throw new RuntimeException("不支持的请求方式");
        }
        if (StringUtils.isEmpty(resultStr)){
            throw new ServiceException("请求返回结果为空");
        }
        JSONObject result = JSON.parseObject(resultStr);


        return null;
    }

    private Map<String, String> handleHeaders(Object headers) {
        Map<String, String> headerMap = (Map<String, String>) headers;
        if (CollectionUtils.isEmpty(headerMap)){
            return null;
        }
        for (Map.Entry<String, String> entry : headerMap.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof List<?>){
                List<String> valueList = (List<String>) value;
                String field = (String) getRefField(valueList).get(valueList.get(1));
                entry.setValue(field);
            }
        }
        return headerMap;
    }

    private Map<String, Object> handleParams(Object params) {
        Map<String, Object> paramsMap = (Map<String, Object>) params;
        if (CollectionUtils.isEmpty(paramsMap)){
            return null;
        }
        for (Map.Entry<String, Object> entry : paramsMap.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof List){
                List<String> valueList = (List<String>) value;
                String field = (String) getRefField(valueList).get(valueList.get(1));
                entry.setValue(field);
            }
        }
        return paramsMap;
    }


    @Override
    public void validate(Chain chain) {

    }

    @Override
    public Map<String, Object> getDetails(Integer index) {
        return null;
    }
}
