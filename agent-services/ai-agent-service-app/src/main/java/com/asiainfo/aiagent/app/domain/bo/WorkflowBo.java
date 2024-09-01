package com.asiainfo.aiagent.app.domain.bo;

import com.asiainfo.aiagent.app.domain.Workflow;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import com.asiainfo.aiagent.app.workflow.LogicFlow;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 应用工作流业务对象 cmp_workflow
 *
 * @author Yang Chao
 * @date 2024-08-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Workflow.class, reverseConvertGenerate = false)
public class WorkflowBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 应用id
     */
    @NotNull(message = "应用id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long appId;


    @NotNull(message = "工作流内容不能为空", groups = { AddGroup.class, EditGroup.class })
    private LogicFlow logicFlowObj;

    /**
     * 工作流内容
     */
    private String logicFlow;


    /**
     * 链名称
     */
    private String chainId;


    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    private String descr;


    /**
     * 版本号
     */
    private String version;

}
