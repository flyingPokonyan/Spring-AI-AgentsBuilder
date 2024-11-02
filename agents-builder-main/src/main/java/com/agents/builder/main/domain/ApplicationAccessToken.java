package com.agents.builder.main.domain;

import com.agents.builder.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.List;
import java.util.Set;

/**
 * 对象 application_access_token
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "application_access_token",autoResultMap = true)
public class ApplicationAccessToken extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @TableId
    private Long applicationId;

    /**
     *
     */
    private String accessToken;

    /**
     *
     */
    private Boolean isActive;

    /**
     *
     */
    private Long accessNum;

    /**
     *
     */
    private Boolean whiteActive;

    /**
     *
     */
    @TableField(value = "white_list", typeHandler = JacksonTypeHandler.class)
    private Set<String> whiteList;

    /**
     *
     */
    private Boolean showSource;


}
