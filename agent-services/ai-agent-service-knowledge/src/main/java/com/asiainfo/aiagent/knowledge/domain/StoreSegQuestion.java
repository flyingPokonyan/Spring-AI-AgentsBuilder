package com.asiainfo.aiagent.knowledge.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 分段问题关联对象 store_seg_question
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("store_seg_question")
public class StoreSegQuestion extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 知识库id
     */
    private Long knowledgeId;

    /**
     * 文档id
     */
    private Long docId;

    /**
     * 分段id
     */
    private Long segId;

    /**
     * 问题id
     */
    private Long questionId;


}
