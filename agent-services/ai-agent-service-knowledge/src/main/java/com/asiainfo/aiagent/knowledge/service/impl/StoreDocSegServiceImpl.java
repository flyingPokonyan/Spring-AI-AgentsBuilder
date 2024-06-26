package com.asiainfo.aiagent.knowledge.service.impl;

import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocSegBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocSegMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 文档片段Service业务层处理
 *
 * @author Yang chao
 * @date 2024-06-25
 */
@RequiredArgsConstructor
@Service
public class StoreDocSegServiceImpl extends ServiceImpl<StoreDocSegMapper,StoreDocSeg> implements IStoreDocSegService {

    private final StoreDocSegMapper baseMapper;

    /**
     * 查询文档片段
     */
    @Override
    public StoreDocSegVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询文档片段列表
     */
    @Override
    public TableDataInfo<StoreDocSegVo> queryPageList(StoreDocSegBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<StoreDocSeg> lqw = buildQueryWrapper(bo);
        Page<StoreDocSegVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询文档片段列表
     */
    @Override
    public List<StoreDocSegVo> queryList(StoreDocSegBo bo) {
        LambdaQueryWrapper<StoreDocSeg> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<StoreDocSeg> buildQueryWrapper(StoreDocSegBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<StoreDocSeg> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getTitle()), StoreDocSeg::getTitle, bo.getTitle());
        lqw.eq(bo.getCharCount() != null, StoreDocSeg::getCharCount, bo.getCharCount());
        lqw.eq(StringUtils.isNotBlank(bo.getContent()), StoreDocSeg::getContent, bo.getContent());
        lqw.eq(bo.getDocId() != null, StoreDocSeg::getDocId, bo.getDocId());
        lqw.eq(bo.getEnabled() != null, StoreDocSeg::getEnabled, bo.getEnabled());
        return lqw;
    }

    /**
     * 新增文档片段
     */
    @Override
    public Boolean insertByBo(StoreDocSegBo bo) {
        StoreDocSeg add = MapstructUtils.convert(bo, StoreDocSeg.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改文档片段
     */
    @Override
    public Boolean updateByBo(StoreDocSegBo bo) {
        StoreDocSeg update = MapstructUtils.convert(bo, StoreDocSeg.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(StoreDocSeg entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除文档片段
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
