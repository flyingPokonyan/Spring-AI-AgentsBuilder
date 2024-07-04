package com.asiainfo.aiagent.app.service.impl;

import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.app.domain.bo.AppBo;
import com.asiainfo.aiagent.app.domain.vo.AppVo;
import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.app.mapper.AppMapper;
import com.asiainfo.aiagent.app.service.IAppService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 应用Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@RequiredArgsConstructor
@Service
public class AppServiceImpl implements IAppService {

    private final AppMapper baseMapper;

    /**
     * 查询应用
     */
    @Override
    public AppVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询应用列表
     */
    @Override
    public TableDataInfo<AppVo> queryPageList(AppBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<App> lqw = buildQueryWrapper(bo);
        Page<AppVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询应用列表
     */
    @Override
    public List<AppVo> queryList(AppBo bo) {
        LambdaQueryWrapper<App> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<App> buildQueryWrapper(AppBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<App> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), App::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getDescr()), App::getDescr, bo.getDescr());
        lqw.eq(bo.getMultipleWheels() != null, App::getMultipleWheels, bo.getMultipleWheels());
        lqw.eq(StringUtils.isNotBlank(bo.getPrologue()), App::getPrologue, bo.getPrologue());
        lqw.eq(bo.getQuestionOptimize() != null, App::getQuestionOptimize, bo.getQuestionOptimize());
        lqw.eq(bo.getParamId() != null, App::getParamId, bo.getParamId());
        lqw.eq(bo.getCategoryId() != null, App::getCategoryId, bo.getCategoryId());
        return lqw;
    }

    /**
     * 新增应用
     */
    @Override
    public Boolean insertByBo(AppBo bo) {
        App add = MapstructUtils.convert(bo, App.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改应用
     */
    @Override
    public Boolean updateByBo(AppBo bo) {
        App update = MapstructUtils.convert(bo, App.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(App entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除应用
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
