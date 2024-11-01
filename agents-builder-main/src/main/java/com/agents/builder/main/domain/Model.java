package com.agents.builder.main.domain;

import com.agents.builder.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 对象 model
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("model")
public class Model extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 
     */
    private Long id;

    /**
     * 
     */
    private String name;

    /**
     * 
     */
    private String modelType;

    /**
     * 
     */
    private String modelName;

    /**
     * 
     */
    private String provider;

    /**
     * 
     */
    private String credential;

    /**
     * 
     */
    private Long userId;

    /**
     * 
     */
    private String meta;

    /**
     * 
     */
    private Integer status;

    /**
     * 
     */
    private String permissionType;


}
