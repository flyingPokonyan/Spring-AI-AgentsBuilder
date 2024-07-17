package com.asiainfo.aiagent.knowledge.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 文档片段对象 store_doc_seg
 *
 * @author Yang chao
 * @date 2024-06-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("store_doc_seg")
public class StoreDocSeg extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 字符数
     */
    private Long charCount;

    /**
     * block id
     */
    private String blockId;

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

    /**
     * 备注
     */
    private String remark;

    /**
     * qa: 问答对
     * text：普通文本
     */
    private String docType;

    private Long knowledgeId;


}
