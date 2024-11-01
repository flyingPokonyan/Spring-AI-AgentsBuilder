package com.agents.builder.main.domain;

import com.agents.builder.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 对象 function_lib
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("function_lib")
public class FunctionLib extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @TableId
    private Long id;

    /**
     *
     */
    private String name;

    /**
     *
     */
    private String desc;

    /**
     *
     */
    private String code;

    /**
     *
     */
    private String inputFieldList;

    /**
     *
     */
    private Long userId;

    /**
     *
     */
    private Boolean isActive;

    /**
     *
     */
    private String permissionType;


}
