package com.asiainfo.aiagent.knowledge.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 知识库文档对象 store_doc
 *
 * @author Yang chao
 * @date 2024-06-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("store_doc")
public class StoreDoc extends BaseEntity {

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
     * 文档状态
     */
    private Integer status;

    /**
     * 启用状态，1：启用，0：禁用
     */
    private Integer enabled;

    /**
     * 命中处理方式，ai：模型优化，no：直接回答
     */
    private String dealMethod;

    /**
     * 描述
     */
    private String descr;


    private Long knowledgeId;


}
