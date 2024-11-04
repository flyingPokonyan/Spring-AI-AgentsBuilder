package com.agents.builder.main.service.impl;

import com.agents.builder.common.core.utils.MapstructUtils;
import com.agents.builder.common.core.utils.StringUtils;
import com.agents.builder.common.mybatis.core.page.TableDataInfo;
import com.agents.builder.common.mybatis.core.page.PageQuery;
import com.agents.builder.main.domain.vo.ProblemVo;
import com.agents.builder.main.service.IApplicationDatasetMappingService;
import com.agents.builder.main.service.IDocumentService;
import com.agents.builder.main.service.IProblemService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.agents.builder.main.domain.bo.DatasetBo;
import com.agents.builder.main.domain.vo.DatasetVo;
import com.agents.builder.main.domain.Dataset;
import com.agents.builder.main.mapper.DatasetMapper;
import com.agents.builder.main.service.IDatasetService;
import org.springframework.transaction.annotation.Transactional;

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
public class DatasetServiceImpl implements IDatasetService {

    private final DatasetMapper baseMapper;

    private final IProblemService problemService;

    private final IDocumentService documentService;

    private final IApplicationDatasetMappingService applicationDatasetMappingService;

    /**
     * 查询
     */
    @Override
    public DatasetVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询列表
     */
    @Override
    public TableDataInfo<DatasetVo> queryPageList(DatasetBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Dataset> lqw = buildQueryWrapper(bo);
        Page<DatasetVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询列表
     */
    @Override
    public List<DatasetVo> queryList(DatasetBo bo) {
        LambdaQueryWrapper<Dataset> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Dataset> buildQueryWrapper(DatasetBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Dataset> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), Dataset::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getDescription()), Dataset::getDescription, bo.getDescription());
        lqw.eq(bo.getType()!=null, Dataset::getType, bo.getType());
        lqw.eq(StringUtils.isNotBlank(bo.getMeta()), Dataset::getMeta, bo.getMeta());
        lqw.eq(bo.getEmbeddingModeId() != null, Dataset::getEmbeddingModeId, bo.getEmbeddingModeId());
        return lqw;
    }

    /**
     * 新增
     */
    @Override
    public Boolean insertByBo(DatasetBo bo) {
        Dataset add = MapstructUtils.convert(bo, Dataset.class);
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
    public Boolean updateByBo(DatasetBo bo) {
        Dataset update = MapstructUtils.convert(bo, Dataset.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Dataset entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除
     */
    @Override
    @Transactional
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        // 删除应用关联
        applicationDatasetMappingService.deleteByDatasetId(ids);
        // 删除所有文档
        documentService.deleteByDatasetId(ids);
        // 删除所有问题
        problemService.deleteByDatasetId(ids);
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<ProblemVo> getProblem(Long id) {
        return problemService.getByDatasetId(List.of(id));
    }

    @Override
    public List<DatasetVo> selectVoBatchIds(List<Long> datasetIdList) {
        return baseMapper.selectVoBatchIds(datasetIdList);
    }
}
