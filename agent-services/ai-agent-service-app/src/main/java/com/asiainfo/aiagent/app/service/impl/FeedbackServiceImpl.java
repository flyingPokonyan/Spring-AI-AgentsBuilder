package com.asiainfo.aiagent.app.service.impl;

import com.asiainfo.aiagent.app.domain.dto.ResolveDto;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.app.domain.bo.FeedbackBo;
import com.asiainfo.aiagent.app.domain.vo.FeedbackVo;
import com.asiainfo.aiagent.app.domain.Feedback;
import com.asiainfo.aiagent.app.mapper.FeedbackMapper;
import com.asiainfo.aiagent.app.service.IFeedbackService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 反馈Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-06-26
 */
@RequiredArgsConstructor
@Service
public class FeedbackServiceImpl implements IFeedbackService {

    private final FeedbackMapper baseMapper;

    /**
     * 查询反馈
     */
    @Override
    public FeedbackVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询反馈列表
     */
    @Override
    public TableDataInfo<FeedbackVo> queryPageList(FeedbackBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Feedback> lqw = buildQueryWrapper(bo);
        Page<FeedbackVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询反馈列表
     */
    @Override
    public List<FeedbackVo> queryList(FeedbackBo bo) {
        LambdaQueryWrapper<Feedback> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Feedback> buildQueryWrapper(FeedbackBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Feedback> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getQuestion()), Feedback::getQuestion, bo.getQuestion());
        lqw.eq(StringUtils.isNotBlank(bo.getAnswer()), Feedback::getAnswer, bo.getAnswer());
        lqw.eq(bo.getStatus() != null, Feedback::getStatus, bo.getStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getDescr()), Feedback::getDescr, bo.getDescr());
        lqw.eq(bo.getAppId() != null, Feedback::getAppId, bo.getAppId());
        lqw.eq(StringUtils.isNotBlank(bo.getType()), Feedback::getType, bo.getType());
        lqw.eq(bo.getDocId() != null, Feedback::getDocId, bo.getDocId());
        return lqw;
    }

    /**
     * 新增反馈
     */
    @Override
    public Boolean insertByBo(FeedbackBo bo) {
        Feedback add = MapstructUtils.convert(bo, Feedback.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改反馈
     */
    @Override
    public Boolean updateByBo(FeedbackBo bo) {
        Feedback update = MapstructUtils.convert(bo, Feedback.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Feedback entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除反馈
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }


    @Override
    public void resolve(ResolveDto dto) {
        // todo LLM优化

        // todo 重新向量化知识块

        // todo 更新反馈状态
    }
}
