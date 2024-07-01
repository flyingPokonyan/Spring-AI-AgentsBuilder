package com.asiainfo.aiagent.prompt.service.impl;

import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.prompt.domain.bo.PromptTemplateBo;
import com.asiainfo.aiagent.prompt.domain.vo.PromptTemplateVo;
import com.asiainfo.aiagent.prompt.domain.PromptTemplate;
import com.asiainfo.aiagent.prompt.mapper.PromptTemplateMapper;
import com.asiainfo.aiagent.prompt.service.IPromptTemplateService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 提示词模版Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-01
 */
@RequiredArgsConstructor
@Service
public class PromptTemplateServiceImpl implements IPromptTemplateService {

    private final PromptTemplateMapper baseMapper;

    /**
     * 查询提示词模版
     */
    @Override
    public PromptTemplateVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询提示词模版列表
     */
    @Override
    public TableDataInfo<PromptTemplateVo> queryPageList(PromptTemplateBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<PromptTemplate> lqw = buildQueryWrapper(bo);
        Page<PromptTemplateVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询提示词模版列表
     */
    @Override
    public List<PromptTemplateVo> queryList(PromptTemplateBo bo) {
        LambdaQueryWrapper<PromptTemplate> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<PromptTemplate> buildQueryWrapper(PromptTemplateBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<PromptTemplate> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), PromptTemplate::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getCategoryId()), PromptTemplate::getCategoryId, bo.getCategoryId());
        lqw.eq(StringUtils.isNotBlank(bo.getContent()), PromptTemplate::getContent, bo.getContent());
        lqw.eq(StringUtils.isNotBlank(bo.getDescr()), PromptTemplate::getDescr, bo.getDescr());
        return lqw;
    }

    /**
     * 新增提示词模版
     */
    @Override
    public Boolean insertByBo(PromptTemplateBo bo) {
        PromptTemplate add = MapstructUtils.convert(bo, PromptTemplate.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改提示词模版
     */
    @Override
    public Boolean updateByBo(PromptTemplateBo bo) {
        PromptTemplate update = MapstructUtils.convert(bo, PromptTemplate.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(PromptTemplate entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除提示词模版
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
