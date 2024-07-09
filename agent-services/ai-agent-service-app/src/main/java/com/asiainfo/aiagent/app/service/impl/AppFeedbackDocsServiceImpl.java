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
import com.asiainfo.aiagent.app.domain.bo.AppFeedbackDocsBo;
import com.asiainfo.aiagent.app.domain.vo.AppFeedbackDocsVo;
import com.asiainfo.aiagent.app.domain.AppFeedbackDocs;
import com.asiainfo.aiagent.app.mapper.AppFeedbackDocsMapper;
import com.asiainfo.aiagent.app.service.IAppFeedbackDocsService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 反馈关联文档Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@RequiredArgsConstructor
@Service
public class AppFeedbackDocsServiceImpl implements IAppFeedbackDocsService {

    private final AppFeedbackDocsMapper baseMapper;

    /**
     * 查询反馈关联文档
     */
    @Override
    public AppFeedbackDocsVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询反馈关联文档列表
     */
    @Override
    public TableDataInfo<AppFeedbackDocsVo> queryPageList(AppFeedbackDocsBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AppFeedbackDocs> lqw = buildQueryWrapper(bo);
        Page<AppFeedbackDocsVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询反馈关联文档列表
     */
    @Override
    public List<AppFeedbackDocsVo> queryList(AppFeedbackDocsBo bo) {
        LambdaQueryWrapper<AppFeedbackDocs> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<AppFeedbackDocs> buildQueryWrapper(AppFeedbackDocsBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<AppFeedbackDocs> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getSegId() != null, AppFeedbackDocs::getSegId, bo.getSegId());
        lqw.eq(bo.getKnowledgeId() != null, AppFeedbackDocs::getKnowledgeId, bo.getKnowledgeId());
        lqw.eq(bo.getDocId() != null, AppFeedbackDocs::getDocId, bo.getDocId());
        lqw.eq(bo.getFeedbackId() != null, AppFeedbackDocs::getFeedbackId, bo.getFeedbackId());
        return lqw;
    }

    /**
     * 新增反馈关联文档
     */
    @Override
    public Boolean insertByBo(AppFeedbackDocsBo bo) {
        AppFeedbackDocs add = MapstructUtils.convert(bo, AppFeedbackDocs.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改反馈关联文档
     */
    @Override
    public Boolean updateByBo(AppFeedbackDocsBo bo) {
        AppFeedbackDocs update = MapstructUtils.convert(bo, AppFeedbackDocs.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(AppFeedbackDocs entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除反馈关联文档
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
