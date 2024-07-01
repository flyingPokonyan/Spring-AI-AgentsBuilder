package com.asiainfo.aiagent.prompt.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 提示词模版对象 prompt_template
 *
 * @author Yang Chao
 * @date 2024-07-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("prompt_template")
public class PromptTemplate extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 名称
     */
    private String name;

    /**
     * 分类id
     */
    private String categoryId;

    /**
     * 内容
     */
    private String content;

    /**
     * 参数列表 ,分隔
     */
    @TableField("params")
    private String paramList;

    /**
     * 描述
     */
    private String descr;


}
