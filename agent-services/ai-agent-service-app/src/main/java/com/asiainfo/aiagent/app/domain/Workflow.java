package com.asiainfo.aiagent.app.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 应用工作流对象 cmp_workflow
 *
 * @author Yang Chao
 * @date 2024-08-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("app_workflow")
public class Workflow extends BaseEntity {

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
     * 工作流内容
     */
    private String logicFlow;


    /**
     * 链id
     *
     */
    private String chainId;


    /**
     * 名称
     */
    private String name;

    /**
     * 版本号
     */
    private String version;

    /**
     * 描述
     */
    private String descr;


}
