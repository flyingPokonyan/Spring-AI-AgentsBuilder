package com.agents.builder.main.domain;

import com.agents.builder.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 对象 application_api_key
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("application_api_key")
public class ApplicationApiKey extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 
     */
    private Long id;

    /**
     * 
     */
    private String secretKey;

    /**
     * 
     */
    private Integer isActive;

    /**
     * 
     */
    private Long applicationId;

    /**
     * 
     */
    private Long userId;

    /**
     * 
     */
    private Integer allowCrossDomain;

    /**
     * 
     */
    private String crossDomainList;


}
