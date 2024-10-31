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
import com.agents.builder.main.domain.bo.ParagraphBo;
import com.agents.builder.main.domain.vo.ParagraphVo;
import com.agents.builder.main.domain.Paragraph;
import com.agents.builder.main.mapper.ParagraphMapper;
import com.agents.builder.main.service.IParagraphService;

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
public class ParagraphServiceImpl implements IParagraphService {

    private final ParagraphMapper baseMapper;

    /**
     * 查询
     */
    @Override
    public ParagraphVo queryById(Date createTime){
        return baseMapper.selectVoById(createTime);
    }

    /**
     * 查询列表
     */
    @Override
    public TableDataInfo<ParagraphVo> queryPageList(ParagraphBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Paragraph> lqw = buildQueryWrapper(bo);
        Page<ParagraphVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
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
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), Paragraph::getStatus, bo.getStatus());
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
    public Boolean deleteWithValidByIds(Collection<Date> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
