package com.asiainfo.aiagent.components.script;


import com.asiainfo.aiagent.components.enums.ScriptLanguage;

import java.util.Map;

public interface ScriptExecutor {

    ScriptLanguage type();

    Object execute(String script, Map<String,Object> params) throws Exception;

    Object compile(String script) throws Exception;
}
