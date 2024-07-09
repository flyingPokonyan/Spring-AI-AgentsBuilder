package com.asiainfo.aiagent.knowledge.service.impl;

import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocBo;
import com.asiainfo.aiagent.knowledge.service.IStoreDocService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreKnowledgeBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreKnowledgeVo;
import com.asiainfo.aiagent.knowledge.domain.StoreKnowledge;
import com.asiainfo.aiagent.knowledge.mapper.StoreKnowledgeMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreKnowledgeService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 知识库Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@RequiredArgsConstructor
@Service
public class StoreKnowledgeServiceImpl implements IStoreKnowledgeService {

    private final StoreKnowledgeMapper baseMapper;

    private final IStoreDocService storeDocService;

    /**
     * 查询知识库
     */
    @Override
    public StoreKnowledgeVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询知识库列表
     */
    @Override
    public TableDataInfo<StoreKnowledgeVo> queryPageList(StoreKnowledgeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<StoreKnowledge> lqw = buildQueryWrapper(bo);
        Page<StoreKnowledgeVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询知识库列表
     */
    @Override
    public List<StoreKnowledgeVo> queryList(StoreKnowledgeBo bo) {
        LambdaQueryWrapper<StoreKnowledge> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<StoreKnowledge> buildQueryWrapper(StoreKnowledgeBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<StoreKnowledge> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), StoreKnowledge::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getDescr()), StoreKnowledge::getDescr, bo.getDescr());
        lqw.eq(StringUtils.isNotBlank(bo.getType()), StoreKnowledge::getType, bo.getType());
        return lqw;
    }

    /**
     * 新增知识库
     */
    @Override
    @Transactional
    public Boolean insertByBo(StoreKnowledgeBo bo) {
        StoreKnowledge add = MapstructUtils.convert(bo, StoreKnowledge.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }

        bo.getDocuments().forEach(doc -> {
            doc.setKnowledgeId(add.getId());
            doc.setType(bo.getDocType());
        });
        // 添加文档与文档段

        return storeDocService.insertBatchByBo(bo.getDocuments());
    }

    /**
     * 修改知识库
     */
    @Override
    public Boolean updateByBo(StoreKnowledgeBo bo) {
        StoreKnowledge update = MapstructUtils.convert(bo, StoreKnowledge.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(StoreKnowledge entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除知识库
     */
    @Override
    @Transactional
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        // 删除文档和文档块

        storeDocService.deletByKnowledgeIds(ids);

        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
