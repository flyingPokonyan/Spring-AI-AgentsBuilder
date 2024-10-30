package com.asiainfo.aiagent.knowledge.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 应用知识库关联对象 app_app_knowledge
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("app_app_knowledge")
public class AppKnowledge extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 应用id
     */
    private Long appId;

    /**
     * 知识库id
     */
    private Long knowledgeId;


}
