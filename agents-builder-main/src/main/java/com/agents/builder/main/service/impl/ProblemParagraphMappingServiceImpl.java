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
import com.agents.builder.main.domain.bo.ProblemParagraphMappingBo;
import com.agents.builder.main.domain.vo.ProblemParagraphMappingVo;
import com.agents.builder.main.domain.ProblemParagraphMapping;
import com.agents.builder.main.mapper.ProblemParagraphMappingMapper;
import com.agents.builder.main.service.IProblemParagraphMappingService;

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
public class ProblemParagraphMappingServiceImpl implements IProblemParagraphMappingService {

    private final ProblemParagraphMappingMapper baseMapper;

    /**
     * 查询
     */
    @Override
    public ProblemParagraphMappingVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询列表
     */
    @Override
    public TableDataInfo<ProblemParagraphMappingVo> queryPageList(ProblemParagraphMappingBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ProblemParagraphMapping> lqw = buildQueryWrapper(bo);
        Page<ProblemParagraphMappingVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询列表
     */
    @Override
    public List<ProblemParagraphMappingVo> queryList(ProblemParagraphMappingBo bo) {
        LambdaQueryWrapper<ProblemParagraphMapping> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ProblemParagraphMapping> buildQueryWrapper(ProblemParagraphMappingBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ProblemParagraphMapping> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getDatasetId() != null, ProblemParagraphMapping::getDatasetId, bo.getDatasetId());
        lqw.eq(bo.getDocumentId() != null, ProblemParagraphMapping::getDocumentId, bo.getDocumentId());
        lqw.eq(bo.getParagraphId() != null, ProblemParagraphMapping::getParagraphId, bo.getParagraphId());
        lqw.eq(bo.getProblemId() != null, ProblemParagraphMapping::getProblemId, bo.getProblemId());
        return lqw;
    }

    /**
     * 新增
     */
    @Override
    public Boolean insertByBo(ProblemParagraphMappingBo bo) {
        ProblemParagraphMapping add = MapstructUtils.convert(bo, ProblemParagraphMapping.class);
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
    public Boolean updateByBo(ProblemParagraphMappingBo bo) {
        ProblemParagraphMapping update = MapstructUtils.convert(bo, ProblemParagraphMapping.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ProblemParagraphMapping entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<ProblemParagraphMappingVo> getByParagraphId(Long paragraphId) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<ProblemParagraphMapping>()
                .eq(ProblemParagraphMapping::getParagraphId, paragraphId));
    }

    @Override
    public List<ProblemParagraphMappingVo> getByProblemId(Long problemId) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<ProblemParagraphMapping>()
                .eq(ProblemParagraphMapping::getProblemId, problemId));
    }

    @Override
    public Boolean unAssociation(Long paragraphId, Long problemId, ProblemParagraphMappingBo bo) {
        return baseMapper.delete(new LambdaQueryWrapper<ProblemParagraphMapping>()
                .eq(ProblemParagraphMapping::getProblemId, problemId)
                .eq(ProblemParagraphMapping::getParagraphId, paragraphId)) > 0;
    }

    @Override
    public Boolean association(Long paragraphId, Long problemId, ProblemParagraphMappingBo bo) {
        ProblemParagraphMapping paragraphMapping = new ProblemParagraphMapping();
        paragraphMapping.setParagraphId(paragraphId);
        paragraphMapping.setProblemId(problemId);
        paragraphMapping.setDatasetId(bo.getDatasetId());
        paragraphMapping.setDocumentId(bo.getDocumentId());
        return baseMapper.insert(paragraphMapping) > 0;
    }

    @Override
    public Boolean deleteByParagraphId(Collection<Long> paragraphIds) {
        return baseMapper.delete(new LambdaQueryWrapper<ProblemParagraphMapping>()
                .in(ProblemParagraphMapping::getParagraphId, paragraphIds)) > 0;
    }

    @Override
    public Boolean deleteByProblemId(Collection<Long> problemIds) {
        return baseMapper.delete(new LambdaQueryWrapper<ProblemParagraphMapping>()
                .in(ProblemParagraphMapping::getProblemId, problemIds)) > 0;
    }
}
