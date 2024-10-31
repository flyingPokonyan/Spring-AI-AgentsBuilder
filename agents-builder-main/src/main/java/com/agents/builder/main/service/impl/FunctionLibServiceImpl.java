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
import com.agents.builder.main.domain.bo.FunctionLibBo;
import com.agents.builder.main.domain.vo.FunctionLibVo;
import com.agents.builder.main.domain.FunctionLib;
import com.agents.builder.main.mapper.FunctionLibMapper;
import com.agents.builder.main.service.IFunctionLibService;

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
public class FunctionLibServiceImpl implements IFunctionLibService {

    private final FunctionLibMapper baseMapper;

    /**
     * 查询
     */
    @Override
    public FunctionLibVo queryById(Date createTime){
        return baseMapper.selectVoById(createTime);
    }

    /**
     * 查询列表
     */
    @Override
    public TableDataInfo<FunctionLibVo> queryPageList(FunctionLibBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<FunctionLib> lqw = buildQueryWrapper(bo);
        Page<FunctionLibVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询列表
     */
    @Override
    public List<FunctionLibVo> queryList(FunctionLibBo bo) {
        LambdaQueryWrapper<FunctionLib> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<FunctionLib> buildQueryWrapper(FunctionLibBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<FunctionLib> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), FunctionLib::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getDesc()), FunctionLib::getDesc, bo.getDesc());
        lqw.eq(StringUtils.isNotBlank(bo.getCode()), FunctionLib::getCode, bo.getCode());
        lqw.eq(StringUtils.isNotBlank(bo.getInputFieldList()), FunctionLib::getInputFieldList, bo.getInputFieldList());
        lqw.eq(bo.getUserId() != null, FunctionLib::getUserId, bo.getUserId());
        lqw.eq(bo.getIsActive() != null, FunctionLib::getIsActive, bo.getIsActive());
        lqw.eq(StringUtils.isNotBlank(bo.getPermissionType()), FunctionLib::getPermissionType, bo.getPermissionType());
        return lqw;
    }

    /**
     * 新增
     */
    @Override
    public Boolean insertByBo(FunctionLibBo bo) {
        FunctionLib add = MapstructUtils.convert(bo, FunctionLib.class);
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
    public Boolean updateByBo(FunctionLibBo bo) {
        FunctionLib update = MapstructUtils.convert(bo, FunctionLib.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(FunctionLib entity){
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
