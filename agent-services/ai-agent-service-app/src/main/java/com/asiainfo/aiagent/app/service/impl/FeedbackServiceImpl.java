package com.asiainfo.aiagent.app.service.impl;

import cn.hutool.core.lang.Assert;
import com.asiainfo.aiagent.app.domain.dto.ResolveDto;
import com.asiainfo.aiagent.common.core.enums.OptimizeType;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocSegMapper;
import com.asiainfo.aiagent.prompt.domain.PromptTemplate;
import com.asiainfo.aiagent.prompt.mapper.PromptTemplateMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.app.domain.bo.FeedbackBo;
import com.asiainfo.aiagent.app.domain.vo.FeedbackVo;
import com.asiainfo.aiagent.app.domain.Feedback;
import com.asiainfo.aiagent.app.mapper.FeedbackMapper;
import com.asiainfo.aiagent.app.service.IFeedbackService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.common.core.enums.OptimizeType.PROMPT;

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

    private final VectorStore vectorStore;

    private final StoreDocSegMapper docSegMapper;

    private final PromptTemplateMapper promptTemplateMapper;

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
        add.setStatus(0);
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
    @Transactional(rollbackFor = Exception.class)
    public void resolve(ResolveDto dto) {
        Feedback feedback = baseMapper.selectById(dto.getFeedbackId());
        Assert.notNull(feedback);
        if (PROMPT.getKey().equals(dto.getStrategy())){
            Assert.notEmpty(dto.getPrompt());
            PromptTemplate promptTemplate = new PromptTemplate();
            promptTemplate.setId(feedback.getPromptId());
            promptTemplate.setContent(dto.getPrompt());
            promptTemplateMapper.updateById(promptTemplate);

            feedback.setStatus(1);

            baseMapper.updateById(feedback);
            return;
        } else {
            throw new ServiceException("暂不支持此策略: " + dto.getStrategy());
        }


        // 重新向量化知识块
//        List<String> segIdList = List.of(feedback.getSegIds().split(","));
//
//        List<String> blockIdList = docSegMapper.selectBatchIds(segIdList).stream().map(StoreDocSeg::getBlockId).collect(Collectors.toList());
//
//
//
//        // todo 更新反馈状态
    }
}
