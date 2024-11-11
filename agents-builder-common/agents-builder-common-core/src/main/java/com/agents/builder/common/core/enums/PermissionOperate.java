package com.agents.builder.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum PermissionOperate {

    APPLICATION_CREATE("APPLICATION:CREATE"),

    APPLICATION_UPDATE("APPLICATION:EDIT"),

    APPLICATION_DELETE("APPLICATION:DELETE"),

    APPLICATION_READ("APPLICATION:READ"),

    DATASET_CREATE("DATASET:CREATE"),

    DATASET_UPDATE("DATASET:EDIT"),

    DATASET_DELETE("DATASET:DELETE"),

    DATASET_READ("DATASET:READ"),

    TEAM_CREATE("TEAM:CREATE"),

    TEAM_UPDATE("TEAM:EDIT"),

    TEAM_DELETE("TEAM:DELETE"),

    TEAM_READ("TEAM:READ"),

    USER_CREATE("USER:CREATE"),

    USER_UPDATE("USER:EDIT"),

    USER_DELETE("USER:DELETE"),

    USER_READ("USER:READ"),

    MODEL_CREATE("MODEL:CREATE"),

    MODEL_UPDATE("MODEL:EDIT"),

    MODEL_DELETE("MODEL:DELETE"),

    MODEL_READ("MODEL:READ"),

    SETTING_CREATE("SETTING:CREATE"),

    SETTING_UPDATE("SETTING:EDIT"),

    SETTING_DELETE("SETTING:DELETE"),

    SETTING_READ("SETTING:READ");

    private String key;

    public static PermissionOperate getByKey(String key) {
        for (PermissionOperate permissionOperate : PermissionOperate.values()) {
            if (permissionOperate.getKey().equals(key)) {
                return permissionOperate;
            }
        }
        return null;
    }

    public static Set<String> getAllKeys() {
        return Arrays.stream(PermissionOperate.values()).map(PermissionOperate::getKey).collect(Collectors.toSet());
    }

    public static Set<String> getCommonUserOptions() {
        return Arrays.stream(PermissionOperate.values()).filter(permissionOperate -> !permissionOperate.getKey().startsWith("USER") && !permissionOperate.getKey().startsWith("SETTING")).map(PermissionOperate::getKey).collect(Collectors.toSet());
    }
}
