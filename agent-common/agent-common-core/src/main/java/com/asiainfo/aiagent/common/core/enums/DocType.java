package com.asiainfo.aiagent.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * doc type
 *
 * @author Angus
 * @date 2024/06/26
 */
@Getter
@AllArgsConstructor
public enum DocType {

    TXT("txt", "txt文本"),
    MD("md", "markdown");

    private final String key;

    private final String value;
}
