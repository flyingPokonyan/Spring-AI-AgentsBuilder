package com.asiainfo.aiagent.knowledge.enums;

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

    DOC("doc", "doc"),

    DOCX("docx", "docx"),

    PDF("pdf", "pdf"),

    MD("md", "markdown");

    private final String key;

    private final String value;

    public static DocType getByKey(String key) {
        for (DocType docType : DocType.values()) {
            if (docType.getKey().equals(key)) {
                return docType;
            }
        }
        return DocType.TXT;
    }
}
