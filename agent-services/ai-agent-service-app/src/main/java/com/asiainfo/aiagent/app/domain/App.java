package com.asiainfo.aiagent.app.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 应用对象 app_app
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("app_app")
public class App extends BaseEntity {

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
     * 描述
     */
    private String descr;

    /**
     * 是否多轮对话，1：是：0否
     */
    private Integer multipleWheels;

    /**
     * 开场白
     */
    private String prologue;

    /**
     * 问题优化，1：开启，0：关闭
     */
    private Integer questionOptimize;

    /**
     * 参数设置id
     */
    private Long paramId;

    /**
     * 应用类型
     */
    private Long categoryId;


}
