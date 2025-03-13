package com.agents.builder.common.script.impl;

import cn.hutool.core.util.ReUtil;
import cn.hutool.core.util.StrUtil;
import com.agents.builder.common.script.common.CommonScriptExecutor;
import com.agents.builder.common.script.common.FunctionExecuter;
import com.agents.builder.common.script.common.GroovyExecuteHandler;
import com.agents.builder.common.script.enums.ScriptLanguage;

import com.agents.builder.common.script.groovy.GroovyFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class JavaExecutorImpl  extends CommonScriptExecutor {


    @Override
    public ScriptLanguage type() {
        return ScriptLanguage.JAVA;
    }

    @Override
    public Object execute(String script, Map<String, Object> params) throws Exception {
        FunctionExecuter functionExecuter = GroovyFactory.getInstance().loadNewInstance(script);
        GroovyExecuteHandler executeHandler = new GroovyExecuteHandler(functionExecuter);
        executeHandler.init();
        Object result = executeHandler.execute(params);
        executeHandler.destroy();
        return result;
    }

    @Override
    public Object compile(String script) throws Exception {
        return null;
    }
}
