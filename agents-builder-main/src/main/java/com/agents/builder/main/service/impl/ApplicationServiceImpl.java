package com.agents.builder.main.service.impl;

import com.agents.builder.common.core.utils.MapstructUtils;
import com.agents.builder.common.core.utils.StringUtils;
import com.agents.builder.common.mybatis.core.page.TableDataInfo;
import com.agents.builder.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.agents.builder.main.domain.bo.ApplicationBo;
import com.agents.builder.main.domain.vo.ApplicationVo;
import com.agents.builder.main.domain.Application;
import com.agents.builder.main.mapper.ApplicationMapper;
import com.agents.builder.main.service.IApplicationService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * Service业务层处理
 *
 * @author Angus
 * @date 2024-10-31
 */
@RequiredArgsConstructor
@Service
public class ApplicationServiceImpl implements IApplicationService {

    private final ApplicationMapper baseMapper;

    /**
     * 查询
     */
    @Override
    public ApplicationVo queryById(Date createTime){
        return baseMapper.selectVoById(createTime);
    }

    /**
     * 查询列表
     */
    @Override
    public TableDataInfo<ApplicationVo> queryPageList(ApplicationBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Application> lqw = buildQueryWrapper(bo);
        Page<ApplicationVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询列表
     */
    @Override
    public List<ApplicationVo> queryList(ApplicationBo bo) {
        LambdaQueryWrapper<Application> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Application> buildQueryWrapper(ApplicationBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Application> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), Application::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getDescription()), Application::getDescription, bo.getDescription());
        lqw.eq(StringUtils.isNotBlank(bo.getPrologue()), Application::getPrologue, bo.getPrologue());
        lqw.eq(bo.getDialogueNumber() != null, Application::getDialogueNumber, bo.getDialogueNumber());
        lqw.eq(StringUtils.isNotBlank(bo.getDatasetSetting()), Application::getDatasetSetting, bo.getDatasetSetting());
        lqw.eq(StringUtils.isNotBlank(bo.getModelSetting()), Application::getModelSetting, bo.getModelSetting());
        lqw.eq(bo.getProblemOptimization() != null, Application::getProblemOptimization, bo.getProblemOptimization());
        lqw.eq(bo.getModelId() != null, Application::getModelId, bo.getModelId());
        lqw.eq(StringUtils.isNotBlank(bo.getIcon()), Application::getIcon, bo.getIcon());
        lqw.eq(StringUtils.isNotBlank(bo.getType()), Application::getType, bo.getType());
        lqw.eq(StringUtils.isNotBlank(bo.getWorkFlow()), Application::getWorkFlow, bo.getWorkFlow());
        lqw.eq(StringUtils.isNotBlank(bo.getModelParamsSetting()), Application::getModelParamsSetting, bo.getModelParamsSetting());
        lqw.eq(bo.getSttModelId() != null, Application::getSttModelId, bo.getSttModelId());
        lqw.eq(bo.getSttModelEnable() != null, Application::getSttModelEnable, bo.getSttModelEnable());
        lqw.eq(bo.getTtsModelId() != null, Application::getTtsModelId, bo.getTtsModelId());
        lqw.eq(bo.getTtsModelEnable() != null, Application::getTtsModelEnable, bo.getTtsModelEnable());
        lqw.eq(StringUtils.isNotBlank(bo.getTtsType()), Application::getTtsType, bo.getTtsType());
        lqw.eq(StringUtils.isNotBlank(bo.getProblemOptimizationPrompt()), Application::getProblemOptimizationPrompt, bo.getProblemOptimizationPrompt());
        return lqw;
    }

    /**
     * 新增
     */
    @Override
    public Boolean insertByBo(ApplicationBo bo) {
        Application add = MapstructUtils.convert(bo, Application.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setCreateTime(add.getCreateTime());
        }
        return flag;
    }

    /**
     * 修改
     */
    @Override
    public Boolean updateByBo(ApplicationBo bo) {
        Application update = MapstructUtils.convert(bo, Application.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Application entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Date> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
