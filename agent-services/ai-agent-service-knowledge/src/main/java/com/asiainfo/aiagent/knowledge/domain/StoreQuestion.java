package com.asiainfo.aiagent.knowledge.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.io.Serial;

/**
 * 问题对象 store_question
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("store_question")
public class StoreQuestion extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 内容
     */
    private String content;

    /**
     * 命中次数
     */
    private Integer hitNum;

    /**
     * 知识库id
     */
    private Long knowledgeId;


}
