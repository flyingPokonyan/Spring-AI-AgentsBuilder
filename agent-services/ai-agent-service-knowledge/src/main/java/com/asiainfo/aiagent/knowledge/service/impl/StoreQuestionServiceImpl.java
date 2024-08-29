package com.asiainfo.aiagent.knowledge.service.impl;

import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.knowledge.domain.StoreSegQuestion;
import com.asiainfo.aiagent.knowledge.service.IStoreSegQuestionService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreQuestionBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreQuestionVo;
import com.asiainfo.aiagent.knowledge.domain.StoreQuestion;
import com.asiainfo.aiagent.knowledge.mapper.StoreQuestionMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreQuestionService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 问题Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
@RequiredArgsConstructor
@Service
public class StoreQuestionServiceImpl implements IStoreQuestionService {

    private final StoreQuestionMapper baseMapper;

    private final IStoreSegQuestionService segQuestionService;

    /**
     * 查询问题
     */
    @Override
    public StoreQuestionVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询问题列表
     */
    @Override
    public TableDataInfo<StoreQuestionVo> queryPageList(StoreQuestionBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<StoreQuestion> lqw = buildQueryWrapper(bo);
        Page<StoreQuestionVo> result = baseMapper.getVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询问题列表
     */
    @Override
    public List<StoreQuestionVo> queryList(StoreQuestionBo bo) {
        LambdaQueryWrapper<StoreQuestion> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<StoreQuestion> buildQueryWrapper(StoreQuestionBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<StoreQuestion> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getContent()), StoreQuestion::getContent, bo.getContent());
        lqw.eq(bo.getHitNum() != null, StoreQuestion::getHitNum, bo.getHitNum());
        lqw.eq(bo.getKnowledgeId() != null, StoreQuestion::getKnowledgeId, bo.getKnowledgeId());
        lqw.eq(bo.getCreateBy() != null, StoreQuestion::getCreateBy, bo.getCreateBy());
        lqw.eq(bo.getCreateTime() != null, StoreQuestion::getCreateTime, bo.getCreateTime());
        return lqw;
    }

    /**
     * 新增问题
     */
    @Override
    public Boolean insertByBo(StoreQuestionBo bo) {
        StoreQuestion add = MapstructUtils.convert(bo, StoreQuestion.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改问题
     */
    @Override
    public Boolean updateByBo(StoreQuestionBo bo) {
        StoreQuestion update = MapstructUtils.convert(bo, StoreQuestion.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(StoreQuestion entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除问题
     */
    @Override
    @Transactional
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        if (CollectionUtils.isEmpty(ids)){
            return true;
        }

        List<Long> segQuestionIds = segQuestionService.getByQuestionIds(ids)
                .stream().map(StoreSegQuestion::getId)
                .collect(Collectors.toList());

        // 删除文档片段关联
        segQuestionService.deleteWithValidByIds(segQuestionIds,true);

        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public Boolean deleteByKnowledgeIds(Collection<Long> knowledgeIds) {
        List<Long> questionIds = getByKnowledgeIds(knowledgeIds).stream().map(StoreQuestion::getId).collect(Collectors.toList());
        return deleteWithValidByIds(questionIds,true);
    }

    private List<StoreQuestion> getByKnowledgeIds(Collection<Long> knowledgeIds) {
        if (CollectionUtils.isEmpty(knowledgeIds)){
            return Collections.emptyList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<StoreQuestion>()
                .in(StoreQuestion::getKnowledgeId, knowledgeIds));
    }
}
