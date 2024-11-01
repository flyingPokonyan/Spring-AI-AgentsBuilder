package com.agents.builder.main.domain;

import com.agents.builder.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 对象 document
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("document")
public class Document extends BaseEntity {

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
    private Long charLength;

    /**
     *
     */
    private Integer status;

    /**
     *
     */
    private Integer isActive;

    /**
     *
     */
    private Integer type;

    /**
     *
     */
    private String meta;

    /**
     *
     */
    private Long datasetId;

    /**
     *
     */
    private String hitHandlingMethod;

    /**
     *
     */
    private Double directlyReturnSimilarity;


}
