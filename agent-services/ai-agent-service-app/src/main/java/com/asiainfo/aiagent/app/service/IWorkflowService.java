package com.asiainfo.aiagent.app.service;

import com.asiainfo.aiagent.app.domain.Workflow;
import com.asiainfo.aiagent.app.domain.bo.WorkflowBo;
import com.asiainfo.aiagent.app.domain.vo.WorkflowVo;
import com.asiainfo.aiagent.app.workflow.LogicFlow;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;

import java.util.Collection;
import java.util.List;

/**
 * 应用工作流Service接口
 *
 * @author Yang Chao
 * @date 2024-08-05
 */
public interface IWorkflowService {

    Workflow getByApp(Long appId, String version);
    /**
     * 查询应用工作流
     */
    WorkflowVo queryById(Long id);

    /**
     * 查询应用工作流列表
     */
    TableDataInfo<WorkflowVo> queryPageList(WorkflowBo bo, PageQuery pageQuery);

    /**
     * 查询应用工作流列表
     */
    List<WorkflowVo> queryList(WorkflowBo bo);

    /**
     * 新增应用工作流
     */
    Boolean insertByBo(WorkflowBo bo);

    /**
     * 修改应用工作流
     */
    Boolean updateByBo(WorkflowBo bo);

    /**
     * 校验并批量删除应用工作流信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean updateLogicFlowByApp(Long appId, String workflowVersion, LogicFlow workFlow);

    Boolean deleteByAppIds(Collection<Long> ids);
}
