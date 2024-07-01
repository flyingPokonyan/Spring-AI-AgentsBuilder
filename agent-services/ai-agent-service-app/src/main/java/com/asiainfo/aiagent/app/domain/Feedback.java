package com.asiainfo.aiagent.app.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.List;

/**
 * 反馈对象 app_feedback
 *
 * @author Yang Chao
 * @date 2024-06-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("app_feedback")
public class Feedback extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 问题
     */
    private String question;

    /**
     * 回答
     */
    private String answer;

    /**
     * 状态，0：待解决，1：已解决
     */
    private Integer status;

    /**
     * 描述
     */
    private String descr;

    /**
     * 应用id
     */
    private Long appId;

    /**
     * 类型
     */
    private String type;

    /**
     * 文档id
     */
    private Long docId;


    private String segIds;

    private Long promptId;


}
