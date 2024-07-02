package com.asiainfo.aiagent.app.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 问题类型对象 app_question_category
 *
 * @author Yang Chao
 * @date 2024-07-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("app_question_category")
public class QuestionCategory extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 类型名称
     */
    private String name;

    /**
     * 对话模式，precision_qa：精准问答模式，precision_de: 精准决策模式，summary_qa：总结问答模式
     */
    private String chatModel;

    /**
     * 提示词模版id
     */
    private Long promptId;

    /**
     * 应用id
     */
    private Long appId;

    /**
     * 描述
     */
    private String descr;


}
