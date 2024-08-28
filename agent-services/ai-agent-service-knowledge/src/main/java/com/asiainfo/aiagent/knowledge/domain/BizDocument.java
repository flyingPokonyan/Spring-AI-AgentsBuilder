package com.asiainfo.aiagent.knowledge.domain;

import com.asiainfo.aiagent.common.web.enums.BusinessType;
import lombok.Data;

@Data
public class BizDocument {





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
    private Integer enabled;


    private Long knowledgeId;

    private Boolean segTitleAsQuestion = false;

    /**
     * qa: 问答对
     * text：普通文本
     */
    private String docType;

    private Boolean insert;

    private BusinessType optType;

    private Long questionId;

    private String question;
}
