package com.asiainfo.aiagent.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum EnableStatus {
    /**
     * 停用
     */
    DISABLE(-1, "停用"),
    /**
     * 启用
     */
    ENABLE(1, "启用");


    private final Integer code;
    private final String info;

}
