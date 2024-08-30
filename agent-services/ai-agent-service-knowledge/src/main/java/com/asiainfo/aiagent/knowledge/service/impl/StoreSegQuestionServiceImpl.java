package com.asiainfo.aiagent.knowledge.service.impl;

import cn.hutool.core.lang.Assert;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.rocketMQ.config.RocketMQConstants;
import com.asiainfo.aiagent.common.rocketMQ.service.MQProducer;
import com.asiainfo.aiagent.common.web.enums.BusinessType;
import com.asiainfo.aiagent.knowledge.domain.BizDocument;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.StoreQuestion;
import com.asiainfo.aiagent.knowledge.domain.StoreSegQuestion;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreSegQuestionBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreSegQuestionVo;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocSegMapper;
import com.asiainfo.aiagent.knowledge.mapper.StoreQuestionMapper;
import com.asiainfo.aiagent.knowledge.mapper.StoreSegQuestionMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.knowledge.service.IStoreSegQuestionService;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 分段问题关联Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
@RequiredArgsConstructor
@Service
public class StoreSegQuestionServiceImpl implements IStoreSegQuestionService {

    private final StoreSegQuestionMapper baseMapper;

    private final StoreDocSegMapper docSegMapper;

    private final StoreQuestionMapper questionMapper;

    private final MQProducer mqProducer;

    /**
     * 查询分段问题关联
     */
    @Override
    public StoreSegQuestionVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public List<StoreDocSegVo> getSegmentList(StoreSegQuestionBo bo, PageQuery pageQuery) {
        List<StoreSegQuestionVo> rows = queryPageList(bo, pageQuery).getRows();
        List<Long> segIdList = rows.stream().map(StoreSegQuestionVo::getSegId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(segIdList)){
            return Collections.emptyList();
        }
        QueryWrapper<StoreDocSeg> qw = Wrappers.query();
        qw.in("sds.id", segIdList);
        return docSegMapper.selectVoByWrapper(qw);
    }


    /**
     * 查询分段问题关联列表
     */
    @Override
    public TableDataInfo<StoreSegQuestionVo> queryPageList(StoreSegQuestionBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<StoreSegQuestion> lqw = buildQueryWrapper(bo);
        Page<StoreSegQuestionVo> result = baseMapper.getVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询分段问题关联列表
     */
    @Override
    public List<StoreSegQuestionVo> queryList(StoreSegQuestionBo bo) {
        LambdaQueryWrapper<StoreSegQuestion> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<StoreSegQuestion> buildQueryWrapper(StoreSegQuestionBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<StoreSegQuestion> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getKnowledgeId() != null, StoreSegQuestion::getKnowledgeId, bo.getKnowledgeId());
        lqw.eq(bo.getDocId() != null, StoreSegQuestion::getDocId, bo.getDocId());
        lqw.eq(bo.getSegId() != null, StoreSegQuestion::getSegId, bo.getSegId());
        lqw.eq(bo.getQuestionId() != null, StoreSegQuestion::getQuestionId, bo.getQuestionId());
        lqw.eq(bo.getCreateBy() != null, StoreSegQuestion::getCreateBy, bo.getCreateBy());
        lqw.eq(bo.getCreateTime() != null, StoreSegQuestion::getCreateTime, bo.getCreateTime());
        return lqw;
    }

    /**
     * 新增分段问题关联
     */
    @Override
    public Boolean insertByBo(StoreSegQuestionBo bo) {


        StoreQuestion storeQuestion = questionMapper.selectById(bo.getQuestionId());

        bo.setOptType(BusinessType.INSERT);
        bo.setKnowledgeId(storeQuestion.getKnowledgeId());
        bo.setQuestion(storeQuestion.getContent());

        Boolean insert = insert(bo);

        mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, List.of(DocUtil.segToBizDocuments(bo)), UUID.randomUUID().toString(),true);

        return insert;
    }

    private Boolean insert(StoreSegQuestionBo bo){
        StoreSegQuestion add = MapstructUtils.convert(bo, StoreSegQuestion.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    @Transactional
    public Boolean addWithQuestion(StoreSegQuestionBo bo) {
        Assert.notEmpty(bo.getQuestion(), "问题不能为空");

        StoreDocSeg docSeg = docSegMapper.selectById(bo.getSegId());

        Assert.notNull(docSeg, "分段不存在");

        StoreQuestion question = StoreQuestion.builder()
                .content(bo.getQuestion())
                .hitNum(0)
                .knowledgeId(docSeg.getKnowledgeId()).build();


        questionMapper.insert(question);

        bo.setQuestionId(question.getId());
        bo.setKnowledgeId(docSeg.getKnowledgeId());
        bo.setDocId(docSeg.getDocId());
        bo.setId(IdWorker.getId());
        bo.setOptType(BusinessType.INSERT);

        Boolean save = insert(bo);

        // 添加问题到向量库

        mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, List.of(DocUtil.segToBizDocuments(bo)), UUID.randomUUID().toString(),true);


        return save;
    }

    @Override
    @Transactional
    public Boolean addSegAndQuestion(List<StoreSegQuestionBo> segQuestionBoList) {

        List<StoreQuestion> questionList = segQuestionBoList.stream().map(bo -> StoreQuestion.builder()
                        .id(bo.getQuestionId())
                        .content(bo.getQuestion())
                        .hitNum(0)
                        .knowledgeId(bo.getKnowledgeId()).build())
                .collect(Collectors.toList());

        questionMapper.insertBatch(questionList);

        segQuestionBoList.forEach(bo -> bo.setId(IdWorker.getId()));

        mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, DocUtil.segQToBizDocuments(segQuestionBoList), UUID.randomUUID().toString(),true);

        List<StoreSegQuestion> storeSegQuestions = segQuestionBoList.stream().map(bo -> MapstructUtils.convert(bo, StoreSegQuestion.class)).collect(Collectors.toList());

        return baseMapper.insertBatch(storeSegQuestions);
    }

    @Override
    @Transactional
    public Boolean deleteById(Long id) {
        //  删除向量库内容

        mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, List.of(getDeleteDocument(baseMapper.selectById(id))), UUID.randomUUID().toString(),true);

        return baseMapper.deleteById(id) > 0;
    }

    @NotNull
    private BizDocument getDeleteDocument(StoreSegQuestion segQuestion) {
        BizDocument bizDocument = new BizDocument();
        bizDocument.setId(segQuestion.getSegId());
        bizDocument.setQuestionId(segQuestion.getQuestionId());
        bizDocument.setDocumentId(segQuestion.getId().toString());
        bizDocument.setDocType(SplitType.DEFAULT_QA.getDocType());
        bizDocument.setKnowledgeId(segQuestion.getKnowledgeId());
        bizDocument.setOptType(BusinessType.DELETE);
        bizDocument.setQuestion(segQuestion.getQuestionId().toString());
        return bizDocument;
    }

    @Override
    public List<StoreSegQuestion> getByQuestionIds(Collection<Long> questionIds) {
        if (CollectionUtils.isEmpty(questionIds)) {
            return Collections.emptyList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<StoreSegQuestion>()
                .in(StoreSegQuestion::getQuestionId, questionIds));
    }



    /**
     * 修改分段问题关联
     */
    @Override
    public Boolean updateByBo(StoreSegQuestionBo bo) {
        StoreSegQuestion update = MapstructUtils.convert(bo, StoreSegQuestion.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(StoreSegQuestion entity) {
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除分段问题关联
     */
    @Override
    @Transactional
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (CollectionUtils.isEmpty(ids)) {
            return true;
        }
        if (isValid) {
            //TODO 做一些业务上的校验,判断是否需要校验
        }

        List<BizDocument> bizDocuments = baseMapper.selectBatchIds(ids)
                .stream().map(item ->
                        getDeleteDocument(item)
                ).collect(Collectors.toList());

        mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, bizDocuments, UUID.randomUUID().toString(),true);

        //  删除向量库内容
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    @Transactional
    public Boolean deleteBySegIds(Collection<Long> segIds) {

        List<StoreSegQuestion> storeSegQuestions  = getBySegIds(segIds);

        if (CollectionUtils.isEmpty(storeSegQuestions)){
            return true;
        }

        List<BizDocument> bizDocuments = storeSegQuestions.stream().map(item -> getDeleteDocument(item)).collect(Collectors.toList());

        mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, bizDocuments, UUID.randomUUID().toString(),true);

        return baseMapper.deleteBatchIds(storeSegQuestions.stream().map(StoreSegQuestion::getId).collect(Collectors.toList())) > 0;
    }

    private List<StoreSegQuestion> getBySegIds(Collection<Long> segIds) {
        if (CollectionUtils.isEmpty(segIds)){
            return Collections.emptyList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<StoreSegQuestion>()
                .in(StoreSegQuestion::getSegId,segIds));
    }

    @Override
    @Transactional
    public Boolean delete(StoreSegQuestionBo bo) {
        Assert.notNull(bo.getQuestionId(),"问题不能为空");
        Assert.notNull(bo.getSegId(),"分段id不能为空");

        StoreSegQuestion storeSegQuestion = baseMapper.selectOne(new LambdaQueryWrapper<StoreSegQuestion>()
                .eq(StoreSegQuestion::getQuestionId, bo.getQuestionId())
                .eq(StoreSegQuestion::getSegId, bo.getSegId()));

        if (storeSegQuestion == null){
            return true;
        }

        // 判断问题是否有其他分段关联，如果没有则直接删除问题
        List<StoreSegQuestion> byQuestionIds = getByQuestionIds(List.of(bo.getQuestionId()));
        if (byQuestionIds.size() == 1 && storeSegQuestion.getSegId().equals(byQuestionIds.get(0).getSegId())){
            questionMapper.deleteById(bo.getQuestionId());
        }

        return deleteById(storeSegQuestion.getId());
    }




}
