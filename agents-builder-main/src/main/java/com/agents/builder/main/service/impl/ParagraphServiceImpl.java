package com.agents.builder.main.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.agents.builder.common.core.utils.MapstructUtils;
import com.agents.builder.common.core.utils.StringUtils;
import com.agents.builder.common.mybatis.core.page.PageQuery;
import com.agents.builder.common.mybatis.core.page.TableDataInfo;
import com.agents.builder.main.domain.Paragraph;
import com.agents.builder.main.domain.Problem;
import com.agents.builder.main.domain.bo.ParagraphBo;
import com.agents.builder.main.domain.bo.ProblemBo;
import com.agents.builder.main.domain.bo.ProblemParagraphMappingBo;
import com.agents.builder.main.domain.vo.ParagraphVo;
import com.agents.builder.main.domain.vo.ProblemParagraphMappingVo;
import com.agents.builder.main.domain.vo.ProblemVo;
import com.agents.builder.main.mapper.ParagraphMapper;
import com.agents.builder.main.mapper.ProblemMapper;
import com.agents.builder.main.service.IParagraphService;
import com.agents.builder.main.service.IProblemParagraphMappingService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service业务层处理
 *
 * @author Angus
 * @date 2024-10-31
 */
@RequiredArgsConstructor
@Service
public class ParagraphServiceImpl implements IParagraphService {

    private final ParagraphMapper baseMapper;

    private final IProblemParagraphMappingService problemParagraphMappingService;

    private final ProblemMapper problemMapper;
    /**
     * 查询
     */
    @Override
    public ParagraphVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询列表
     */
    @Override
    public TableDataInfo<ParagraphVo> queryPageList(ParagraphBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Paragraph> lqw = buildQueryWrapper(bo);
        Page<ParagraphVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        result.getRecords().forEach(item->item.setCharLength(item.getContent().length()));
        return TableDataInfo.build(result);
    }

    /**
     * 查询列表
     */
    @Override
    public List<ParagraphVo> queryList(ParagraphBo bo) {
        LambdaQueryWrapper<Paragraph> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Paragraph> buildQueryWrapper(ParagraphBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Paragraph> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getContent()), Paragraph::getContent, bo.getContent());
        lqw.eq(StringUtils.isNotBlank(bo.getTitle()), Paragraph::getTitle, bo.getTitle());
        lqw.eq(bo.getStatus()!=null, Paragraph::getStatus, bo.getStatus());
        lqw.eq(bo.getHitNum() != null, Paragraph::getHitNum, bo.getHitNum());
        lqw.eq(bo.getIsActive() != null, Paragraph::getIsActive, bo.getIsActive());
        lqw.eq(bo.getDatasetId() != null, Paragraph::getDatasetId, bo.getDatasetId());
        lqw.eq(bo.getDocumentId() != null, Paragraph::getDocumentId, bo.getDocumentId());
        return lqw;
    }

    /**
     * 新增
     */
    @Override
    public Boolean insertByBo(ParagraphBo bo) {
        Paragraph add = MapstructUtils.convert(bo, Paragraph.class);
        validEntityBeforeSave(add);

        add.setIsActive(true);

        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改
     */
    @Override
    public Boolean updateByBo(ParagraphBo bo) {
        Paragraph update = MapstructUtils.convert(bo, Paragraph.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Paragraph entity){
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
        // 删除问题关联
        problemParagraphMappingService.deleteByParagraphId(ids);

        // todo 删除向量
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<ProblemVo> getProblem(Long id) {
        List<Long> problemIds = problemParagraphMappingService.getByParagraphId(id)
                .stream().map(ProblemParagraphMappingVo::getProblemId)
                .collect(Collectors.toList());
        return problemMapper.selectVoBatchIds(problemIds);
    }

    @Override
    @Transactional
    public Boolean addProblem(Long id, Long docId,ProblemBo bo) {
        ProblemParagraphMappingBo problemParagraphMappingBo = new ProblemParagraphMappingBo();
        problemParagraphMappingBo.setParagraphId(id);
        problemParagraphMappingBo.setProblemId(bo.getId());
        problemParagraphMappingBo.setDatasetId(bo.getDatasetId());
        problemParagraphMappingBo.setDocumentId(docId);
        problemParagraphMappingService.insertByBo(problemParagraphMappingBo);

        return problemMapper.insert(MapstructUtils.convert(bo, Problem.class)) > 0;
    }

    @Override
    public Boolean insertBatch(List<Paragraph> paragraphs) {
        return baseMapper.insertBatch(paragraphs);
    }

    @Override
    @Transactional
    public Boolean deleteByDocId(Collection<Long> docIds) {
        List<Paragraph> paragraphs = getByDocIds(docIds);
        if (CollUtil.isEmpty(paragraphs)) {
            return true;
        }
        return deleteWithValidByIds(paragraphs.stream().map(Paragraph::getId).collect(Collectors.toList()), true);
    }

    @Override
    public List<ParagraphVo> selectVoBatchIds(Collection<Long> ids) {
        return baseMapper.selectVoBatchIds(ids);
    }

    private List<Paragraph> getByDocIds(Collection<Long> docIds) {
        return baseMapper.selectList(new LambdaQueryWrapper<Paragraph>()
                .in(Paragraph::getDocumentId, docIds));
    }
}
