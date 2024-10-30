package com.asiainfo.aiagent.knowledge.service.impl;

import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.knowledge.domain.bo.AppKnowledgeBo;
import com.asiainfo.aiagent.knowledge.domain.vo.AppKnowledgeVo;
import com.asiainfo.aiagent.knowledge.domain.AppKnowledge;
import com.asiainfo.aiagent.knowledge.mapper.AppKnowledgeMapper;
import com.asiainfo.aiagent.knowledge.service.IAppKnowledgeService;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 应用知识库关联Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@RequiredArgsConstructor
@Service
public class AppKnowledgeServiceImpl extends ServiceImpl<AppKnowledgeMapper, AppKnowledge> implements IAppKnowledgeService {

    private final AppKnowledgeMapper baseMapper;

    /**
     * 查询应用知识库关联
     */
    @Override
    public AppKnowledgeVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询应用知识库关联列表
     */
    @Override
    public TableDataInfo<AppKnowledgeVo> queryPageList(AppKnowledgeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AppKnowledge> lqw = buildQueryWrapper(bo);
        Page<AppKnowledgeVo> result = baseMapper.getVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询应用知识库关联列表
     */
    @Override
    public List<AppKnowledgeVo> queryList(AppKnowledgeBo bo) {
        LambdaQueryWrapper<AppKnowledge> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<AppKnowledge> buildQueryWrapper(AppKnowledgeBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<AppKnowledge> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getAppId() != null, AppKnowledge::getAppId, bo.getAppId());
        lqw.eq(bo.getKnowledgeId() != null, AppKnowledge::getKnowledgeId, bo.getKnowledgeId());
        return lqw;
    }

    /**
     * 新增应用知识库关联
     */
    @Override
    public Boolean insertByBo(AppKnowledgeBo bo) {
        AppKnowledge add = MapstructUtils.convert(bo, AppKnowledge.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改应用知识库关联
     */
    @Override
    public Boolean updateByBo(AppKnowledgeBo bo) {
        AppKnowledge update = MapstructUtils.convert(bo, AppKnowledge.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(AppKnowledge entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除应用知识库关联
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
    public List<AppKnowledge> getByAppIds(Collection<Long> appId) {

        return baseMapper.selectList(new LambdaQueryWrapper<AppKnowledge>()
                .in(AppKnowledge::getAppId,appId));
    }

    @Override
    public void deleteByAppIds(Collection<Long> appIds) {
        List<Long> ids = getByAppIds(appIds).stream().map(AppKnowledge::getId).collect(Collectors.toList());

        deleteWithValidByIds(ids,true);
    }

    @Override
    public Boolean deleteByKnowledgeIds(Collection<Long> knowledgeIds) {
        if (CollectionUtils.isEmpty(knowledgeIds)){
            return true;
        }
        return baseMapper.delete(new LambdaQueryWrapper<AppKnowledge>()
                .in(AppKnowledge::getKnowledgeId, knowledgeIds)) > 0;
    }
}
