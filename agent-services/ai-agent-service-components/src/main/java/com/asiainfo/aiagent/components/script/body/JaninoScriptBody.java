package com.asiainfo.aiagent.components.script.body;


import java.util.Map;

public interface JaninoScriptBody<T> {
    T body(Map<String,Object> wrap);
}
