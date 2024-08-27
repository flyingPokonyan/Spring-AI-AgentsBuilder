package com.asiainfo.aiagent.app.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AppType {

    COMMON(0, "通用应用"),

    WORKFLOW(1, "工作流应用")
    ;


    private Integer code;

    private String name;

    public static AppType getAppType(String type) {
        for (AppType appType : AppType.values()) {
            if (appType.name().equalsIgnoreCase(type)) {
                return appType;
            }
        }
        return null;
    }
}
