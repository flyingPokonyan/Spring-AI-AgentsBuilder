package com.asiainfo.aiagent.app.service.impl;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson2.JSON;
import com.asiainfo.aiagent.app.domain.Workflow;
import com.asiainfo.aiagent.app.domain.bo.WorkflowBo;
import com.asiainfo.aiagent.app.domain.vo.WorkflowVo;
import com.asiainfo.aiagent.app.mapper.WorkflowMapper;
import com.asiainfo.aiagent.app.service.IWorkflowService;
import com.asiainfo.aiagent.app.workflow.LogicFlow;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 应用工作流Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-08-05
 */
@RequiredArgsConstructor
@Service
public class WorkflowServiceImpl implements IWorkflowService {

    private final WorkflowMapper baseMapper;

    @Override
    public Workflow getByApp(Long appId, String version) {
        Assert.notNull(appId);
        Workflow workflow = baseMapper.selectOne(new LambdaQueryWrapper<Workflow>()
                .eq(Workflow::getAppId, appId)
                .eq(Workflow::getVersion, version));
        if (workflow == null) {
            return getAppDefault(appId);
        }
        return workflow;
    }

    private Workflow getAppDefault(Long appId) {
        return baseMapper.selectOne(new LambdaQueryWrapper<Workflow>()
                .eq(Workflow::getAppId, appId)
                .orderByDesc(Workflow::getCreateTime)
                .last("limit 1"));
    }


    /**
     * 查询应用工作流
     */
    @Override
    public WorkflowVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询应用工作流列表
     */
    @Override
    public TableDataInfo<WorkflowVo> queryPageList(WorkflowBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Workflow> lqw = buildQueryWrapper(bo);
        Page<WorkflowVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询应用工作流列表
     */
    @Override
    public List<WorkflowVo> queryList(WorkflowBo bo) {
        LambdaQueryWrapper<Workflow> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Workflow> buildQueryWrapper(WorkflowBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Workflow> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getAppId() != null, Workflow::getAppId, bo.getAppId());
        lqw.eq(StringUtils.isNotBlank(bo.getChainId()), Workflow::getChainId, bo.getChainId());
        lqw.like(StringUtils.isNotBlank(bo.getName()), Workflow::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getDescr()), Workflow::getDescr, bo.getDescr());
        lqw.eq(StringUtils.isNotBlank(bo.getVersion()), Workflow::getVersion, bo.getVersion());
        return lqw;
    }

    /**
     * 新增应用工作流
     */
    @Override
    public Boolean insertByBo(WorkflowBo bo) {
        Workflow add = MapstructUtils.convert(bo, Workflow.class);
        validEntityBeforeSave(add);
        // 更新数据库
        add.setLogicFlow(JSON.toJSONString(bo.getLogicFlowObj()));

        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改应用工作流
     */
    @Override
    @Transactional
    public Boolean updateByBo(WorkflowBo bo) {
        Workflow update = MapstructUtils.convert(bo, Workflow.class);

        update.setLogicFlow(JSON.toJSONString(bo.getLogicFlowObj()));

        validEntityBeforeSave(update);

        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Workflow entity) {
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除应用工作流
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public Boolean updateLogicFlowByApp(Long appId, String workflowVersion, LogicFlow workFlow) {
        return baseMapper.update(new LambdaUpdateWrapper<Workflow>()
                .set(Workflow::getLogicFlow, JSON.toJSONString(workFlow))
                .eq(Workflow::getAppId, appId)
                .eq(StringUtils.isNotBlank(workflowVersion),Workflow::getVersion, workflowVersion)
        ) > 0;
    }

    @Override
    public Boolean deleteByAppIds(Collection<Long> ids) {
        if (CollectionUtils.isEmpty(ids)){
            return true;
        }
        return baseMapper.delete(new LambdaQueryWrapper<Workflow>()
                .in(Workflow::getAppId, ids)) > 0;
    }
}
