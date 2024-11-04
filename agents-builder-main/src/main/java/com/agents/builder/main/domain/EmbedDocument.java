package com.agents.builder.main.domain;

import com.agents.builder.common.web.enums.BusinessType;
import lombok.Data;

@Data
public class EmbedDocument {


    /**
     * 文档片段id
     */
    private Long id;

    /**
     * 向量库文档id
     */
    private String documentId;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 文档id
     */
    private Long docId;

    /**
     * 是否启用
     */
    private Boolean active;


    private Long datasetId;

    private Boolean insert;

    private BusinessType optType;

    private Long problemId;

    private String problem;
}
