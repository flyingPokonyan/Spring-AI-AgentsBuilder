package com.agents.builder.common.core.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum BizTargetType {

    APP("APPLICATION"),

    DATASET("DATASET");

    private String key;

    public static BizTargetType findKey(String key) {
        for (BizTargetType item : BizTargetType.values()) {
            if (item.getKey().equals(key)) {
                return item;
            }
        }
        return null;
    }
}
