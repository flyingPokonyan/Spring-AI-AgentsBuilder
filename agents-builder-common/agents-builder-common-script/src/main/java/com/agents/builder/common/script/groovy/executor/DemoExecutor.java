package com.agents.builder.common.script.groovy.executor;


import cn.hutool.http.HttpUtil;
import com.agents.builder.common.script.common.FunctionExecuter;
import com.alibaba.fastjson2.JSONObject;

import java.util.Map;

public class DemoExecutor extends FunctionExecuter {
    @Override
    public Object execute(Map<String, Object> params) throws Exception {
        String result = HttpUtil.post("http://localhost:6789/action/exec/sql", (String) params.get("jsonbody"));
        JSONObject resObj = JSONObject.parseObject(result);
        return resObj.get("data");
    }
}
