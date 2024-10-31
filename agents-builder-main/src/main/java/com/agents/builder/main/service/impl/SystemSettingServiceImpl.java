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
import com.agents.builder.main.domain.bo.SystemSettingBo;
import com.agents.builder.main.domain.vo.SystemSettingVo;
import com.agents.builder.main.domain.SystemSetting;
import com.agents.builder.main.mapper.SystemSettingMapper;
import com.agents.builder.main.service.ISystemSettingService;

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
public class SystemSettingServiceImpl implements ISystemSettingService {

    private final SystemSettingMapper baseMapper;

    /**
     * 查询
     */
    @Override
    public SystemSettingVo queryById(Date createTime){
        return baseMapper.selectVoById(createTime);
    }

    /**
     * 查询列表
     */
    @Override
    public TableDataInfo<SystemSettingVo> queryPageList(SystemSettingBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<SystemSetting> lqw = buildQueryWrapper(bo);
        Page<SystemSettingVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询列表
     */
    @Override
    public List<SystemSettingVo> queryList(SystemSettingBo bo) {
        LambdaQueryWrapper<SystemSetting> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<SystemSetting> buildQueryWrapper(SystemSettingBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<SystemSetting> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getType() != null, SystemSetting::getType, bo.getType());
        lqw.eq(StringUtils.isNotBlank(bo.getMeta()), SystemSetting::getMeta, bo.getMeta());
        return lqw;
    }

    /**
     * 新增
     */
    @Override
    public Boolean insertByBo(SystemSettingBo bo) {
        SystemSetting add = MapstructUtils.convert(bo, SystemSetting.class);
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
    public Boolean updateByBo(SystemSettingBo bo) {
        SystemSetting update = MapstructUtils.convert(bo, SystemSetting.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(SystemSetting entity){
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
