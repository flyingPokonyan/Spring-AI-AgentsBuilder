package com.asiainfo.aiagent.components.script.body;


import java.util.Map;

public interface ScriptBody<T> {
    T body(Map<String,Object> params);
}
