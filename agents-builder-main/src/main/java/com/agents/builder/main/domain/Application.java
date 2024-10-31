package com.agents.builder.main.domain;

import com.agents.builder.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 对象 application
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("application")
public class Application extends BaseEntity {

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
    private String description;

    /**
     * 
     */
    private String prologue;

    /**
     * 
     */
    private Long dialogueNumber;

    /**
     * 
     */
    private String datasetSetting;

    /**
     * 
     */
    private String modelSetting;

    /**
     * 
     */
    private Integer problemOptimization;

    /**
     * 
     */
    private Long modelId;

    /**
     * 
     */
    private String icon;

    /**
     * 
     */
    private String type;

    /**
     * 
     */
    private String workFlow;

    /**
     * 
     */
    private String modelParamsSetting;

    /**
     * 
     */
    private Long sttModelId;

    /**
     * 
     */
    private Integer sttModelEnable;

    /**
     * 
     */
    private Long ttsModelId;

    /**
     * 
     */
    private Integer ttsModelEnable;

    /**
     * 
     */
    private String ttsType;

    /**
     * 
     */
    private String problemOptimizationPrompt;


}
