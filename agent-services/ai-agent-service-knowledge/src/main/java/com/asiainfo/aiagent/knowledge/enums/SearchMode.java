package com.asiainfo.aiagent.knowledge.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SearchMode {

    EMBEDDING("embedding","向量检索");

    private String key;

    private String name;
}
