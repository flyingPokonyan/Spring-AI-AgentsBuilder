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
import com.asiainfo.aiagent.app.domain.bo.QuestionCategoryBo;
import com.asiainfo.aiagent.app.domain.vo.QuestionCategoryVo;
import com.asiainfo.aiagent.app.domain.QuestionCategory;
import com.asiainfo.aiagent.app.mapper.QuestionCategoryMapper;
import com.asiainfo.aiagent.app.service.IQuestionCategoryService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 问题类型Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-02
 */
@RequiredArgsConstructor
@Service
public class QuestionCategoryServiceImpl implements IQuestionCategoryService {

    private final QuestionCategoryMapper baseMapper;

    /**
     * 查询问题类型
     */
    @Override
    public QuestionCategoryVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询问题类型列表
     */
    @Override
    public TableDataInfo<QuestionCategoryVo> queryPageList(QuestionCategoryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<QuestionCategory> lqw = buildQueryWrapper(bo);
        Page<QuestionCategoryVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询问题类型列表
     */
    @Override
    public List<QuestionCategoryVo> queryList(QuestionCategoryBo bo) {
        LambdaQueryWrapper<QuestionCategory> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<QuestionCategory> buildQueryWrapper(QuestionCategoryBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<QuestionCategory> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), QuestionCategory::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getChatModel()), QuestionCategory::getChatModel, bo.getChatModel());
        lqw.eq(bo.getAppId() != null, QuestionCategory::getAppId, bo.getAppId());
        lqw.eq(StringUtils.isNotBlank(bo.getDescr()), QuestionCategory::getDescr, bo.getDescr());
        return lqw;
    }

    /**
     * 新增问题类型
     */
    @Override
    public Boolean insertByBo(QuestionCategoryBo bo) {
        QuestionCategory add = MapstructUtils.convert(bo, QuestionCategory.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改问题类型
     */
    @Override
    public Boolean updateByBo(QuestionCategoryBo bo) {
        QuestionCategory update = MapstructUtils.convert(bo, QuestionCategory.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(QuestionCategory entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除问题类型
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        if (CollectionUtils.isEmpty(ids)){
            return true;
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<QuestionCategory> getByAppIds(Collection<Long> appIds) {
        return baseMapper.selectList(new LambdaQueryWrapper<QuestionCategory>()
                .in(QuestionCategory::getAppId,appIds));
    }

    @Override
    public Boolean insertBatchByBo(List<QuestionCategoryBo> questionCategories) {
        if (CollectionUtils.isEmpty(questionCategories)){
            return false;
        }
        List<QuestionCategory> categoryList = questionCategories.stream().map(item -> MapstructUtils.convert(item, QuestionCategory.class)).collect(Collectors.toList());
        return baseMapper.insertBatch(categoryList);
    }



    @Override
    @Transactional
    public Boolean deleteByAppIds(Collection<Long> appIds) {
        List<Long> ids = getByAppIds(appIds).stream().map(QuestionCategory::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ids)){
            return true;
        }
        return deleteWithValidByIds(ids, true);
    }
}
