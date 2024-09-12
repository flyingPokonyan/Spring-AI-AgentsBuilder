package com.asiainfo.aiagent.app.domain.bo;

import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.app.workflow.LogicFlow;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * 应用业务对象 app_app
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = App.class, reverseConvertGenerate = false)
public class AppBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 名称
     */
    @NotBlank(message = "名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    /**
     * 描述
     */
    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String descr;

    /**
     * logo地址
     */
    private String logo;

    /**
     * 应用类型
     * 0：普通，
     * 1：高级编排
     */
    private Integer type;

    /**
     * 是否多轮对话，1：是：0否
     */
    private Integer multipleWheels;

    /**
     * 开场白
     */
    private String prologue;
    /**
     * 问题优化
     */
    private Integer questionOptimize;

    /**
     * 默认提示词模版
     */
    private String defaultPrompt;

    /**
     * 问题联系人
     */
    private String contact;


    /**
     * 模型设置
     */
    private App.ModelSetting modelSetting;


    /**
     * 知识库设置
     */
    private App.KnowledgeStoreSetting knowledgeStoreSetting;


    /**
     * 工作流版本
     */
    private String workflowVersion;


    /**
     * 知识库id列表
     */
    private List<Long> knowledgeIds;


    private List<QuestionCategoryBo> questionCategories;

    private LogicFlow workFlow;




}
