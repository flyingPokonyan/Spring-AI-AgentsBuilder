package com.asiainfo.aiagent.knowledge.service.impl;

import cn.hutool.core.lang.Assert;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.rocketMQ.config.RocketMQConstants;
import com.asiainfo.aiagent.common.rocketMQ.service.MQProducer;
import com.asiainfo.aiagent.common.web.enums.BusinessType;
import com.asiainfo.aiagent.knowledge.domain.BizDocument;
import com.asiainfo.aiagent.knowledge.domain.StoreDoc;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.StoreSegQuestion;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocSegBo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreSegQuestionBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocMapper;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocSegMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.knowledge.service.IStoreSegQuestionService;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 文档片段Service业务层处理
 *
 * @author Yang chao
 * @date 2024-06-25
 */
@RequiredArgsConstructor
@Service
public class StoreDocSegServiceImpl extends ServiceImpl<StoreDocSegMapper, StoreDocSeg> implements IStoreDocSegService {

    private final StoreDocSegMapper baseMapper;

    private final StoreDocMapper storeDocMapper;

    private final MQProducer mqProducer;

    private final IStoreSegQuestionService segQuestionService;

    /**
     * 查询文档片段
     */
    @Override
    public StoreDocSegVo queryById(Long id) {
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
        lqw.like(StringUtils.isNotBlank(bo.getTitle()), StoreDocSeg::getTitle, bo.getTitle());
        lqw.eq(bo.getCharCount() != null, StoreDocSeg::getCharCount, bo.getCharCount());
        lqw.eq(StringUtils.isNotBlank(bo.getContent()), StoreDocSeg::getContent, bo.getContent());
        lqw.eq(bo.getDocId() != null, StoreDocSeg::getDocId, bo.getDocId());
        lqw.eq(bo.getEnabled() != null, StoreDocSeg::getEnabled, bo.getEnabled());
        return lqw;
    }


    @Override
    @Transactional
    public Boolean insertBatchByBo(List<StoreDocSegBo> segBoList) {

        segBoList.forEach(seg -> {
            seg.setId(IdWorker.getId());
            seg.setBlockId(UUID.randomUUID().toString());
            seg.setOptType(BusinessType.INSERT);
        });

        // 存储到向量库
        mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, DocUtil.segToBizDocuments(segBoList),UUID.randomUUID().toString(),true);


        addQuestion(segBoList);
        List<StoreDocSeg> segList = segBoList.stream()
                .map(bo -> {
                    StoreDocSeg docSeg = MapstructUtils.convert(bo, StoreDocSeg.class);
                    docSeg.setEnabled(EnableStatus.ENABLE.getCode());
                    return docSeg;
                })
                .collect(Collectors.toList());

        return baseMapper.insertBatch(segList);
    }

    @Override
    public List<StoreDocSegVo> getVoByDocIds(List<Long> docIds) {
        if (CollectionUtils.isEmpty(docIds)) {
            return Collections.emptyList();
        }
        return baseMapper.selectVoList(new LambdaQueryWrapper<StoreDocSeg>()
                .in(StoreDocSeg::getDocId,docIds));
    }

    @Override
    public List<StoreDocSegVo> getVoByIds(Collection<Long> segIds) {
        if (CollectionUtils.isEmpty(segIds)) {
            return Collections.emptyList();
        }
        QueryWrapper<StoreDocSeg> qw = Wrappers.query();
        qw.in("sds.id", segIds);

        return baseMapper.selectVoByWrapper(qw);
    }

    /**
     * 新增文档片段
     */
    @Override
    @Transactional
    public Boolean insertByBo(StoreDocSegBo bo) {

        StoreDoc storeDoc = storeDocMapper.selectById(bo.getDocId());

        Assert.notNull(storeDoc, "文档不存在");
        bo.setId(IdWorker.getId());

        bo.setDocType(Optional.ofNullable(bo.getDocType()).orElse(SplitType.DEFAULT_QA.getDocType()));

        bo.setBlockId(UUID.randomUUID().toString());

        bo.setKnowledgeId(storeDoc.getKnowledgeId());
        bo.setOptType(BusinessType.INSERT);
        Assert.notEmpty(bo.getDocType(), "文档类型不能为空");

        StoreDocSeg add = MapstructUtils.convert(bo, StoreDocSeg.class);
        validEntityBeforeSave(add);

        add.setEnabled(EnableStatus.ENABLE.getCode());

        add.setCharCount(Long.valueOf(bo.getContent().length()));


        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        List<StoreDocSegBo> docSegBoList = List.of(bo);
        addQuestion(docSegBoList);

        mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, DocUtil.segToBizDocuments(docSegBoList),UUID.randomUUID().toString(),true);


        return flag;
    }

    private void addQuestion(List<StoreDocSegBo> segList) {

        List<StoreSegQuestionBo> segQuestionBos = new ArrayList<>();

        for (StoreDocSegBo docSegBo : segList) {
            if (SplitType.DEFAULT_QA.getDocType().equals(docSegBo.getDocType()) || docSegBo.getSegTitleAsQuestion()){
                StoreSegQuestionBo segQuestionBo = new StoreSegQuestionBo();
                segQuestionBo.setDocId(docSegBo.getDocId());
                segQuestionBo.setKnowledgeId(docSegBo.getKnowledgeId());
                segQuestionBo.setSegId(docSegBo.getId());
                segQuestionBo.setQuestion(docSegBo.getTitle());
                segQuestionBo.setQuestionId(IdWorker.getId());
                segQuestionBo.setOptType(BusinessType.INSERT);
                segQuestionBos.add(segQuestionBo);

                docSegBo.setDocType(SplitType.CUSTOMIZE.getDocType());
            }
        }

        if (!CollectionUtils.isEmpty(segQuestionBos)){
            // QA问答对标题添加问题
            segQuestionService.addSegAndQuestion(segQuestionBos);
        }

    }

    /**
     * 修改文档片段
     */
    @Override
    @Transactional
    public Boolean updateByBo(StoreDocSegBo bo) {
//        bo.setDocType(Optional.ofNullable(bo.getDocType()).orElse(SplitType.DEFAULT_QA.getDocType()));

        StoreDocSeg docSeg = baseMapper.selectById(bo.getId());

        Assert.notNull(docSeg, "文档片段不存在");

        bo.setKnowledgeId(docSeg.getKnowledgeId());

        bo.setDocType(docSeg.getDocType());

        bo.setDocId(docSeg.getDocId());

        bo.setTitle(StringUtils.isNotBlank(bo.getTitle()) ? bo.getTitle() : docSeg.getTitle());

        bo.setEnabled(Optional.ofNullable(bo.getEnabled()).orElse(docSeg.getEnabled()));

        bo.setOptType(BusinessType.UPDATE);
        // 更新向量库文档
        if (!docSeg.getContent().equals(bo.getContent())) {

            bo.setBlockId(docSeg.getBlockId());
            bo.setId(docSeg.getId());
            if (StringUtils.isEmpty(bo.getContent())) {
                bo.setContent(docSeg.getContent());
            }

            mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, DocUtil.segToBizDocuments(List.of(bo)),UUID.randomUUID().toString(),true);
        }

        StoreDocSeg update = MapstructUtils.convert(bo, StoreDocSeg.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(StoreDocSeg entity) {
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除文档片段
     */
    @Override
    @Transactional
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        if (CollectionUtils.isEmpty(ids)) {
            return true;
        }

        // 删除问题关联
        segQuestionService.deleteBySegIds(ids);

        mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, getDeleteDocument(baseMapper.selectBatchIds(ids)), UUID.randomUUID().toString(),true);

        mqProducer.sendSecureMsg(RocketMQConstants.CHAT_RECORD_DOC_REL_TOPIC, ids,UUID.randomUUID(),false);

        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    @Transactional
    public Boolean deleteByDocId(Collection<Long> docIds) {
        List<StoreDocSeg> docSegList = getByDocIds(docIds);

        if (CollectionUtils.isEmpty(docSegList)) {
            return true;
        }

        // 删除问题关联
        segQuestionService.deleteBySegIds(docSegList.stream().map(StoreDocSeg::getId).collect(Collectors.toList()));


        mqProducer.sendSecureMsg(RocketMQConstants.DOC_EMBED_TOPIC, getDeleteDocument(docSegList), UUID.randomUUID().toString(),true);


        List<Long> segIds = docSegList.stream().map(StoreDocSeg::getId).collect(Collectors.toList());

        mqProducer.sendSecureMsg(RocketMQConstants.CHAT_RECORD_DOC_REL_TOPIC, segIds,UUID.randomUUID(),false);

        baseMapper.deleteBatchIds(segIds);
        return true;
    }

    private List<BizDocument> getDeleteDocument(List<StoreDocSeg> docSegList) {
        return docSegList.stream().map(item->{
            BizDocument bizDocument = new BizDocument();
            bizDocument.setId(item.getId());
            bizDocument.setDocumentId(item.getId().toString());
            bizDocument.setDocType(SplitType.CUSTOMIZE.getDocType());
            bizDocument.setKnowledgeId(item.getKnowledgeId());
            bizDocument.setContent(item.getContent());
            bizDocument.setOptType(BusinessType.DELETE);
            return bizDocument;
        }).collect(Collectors.toList());
    }

    @Override
    public List<StoreDocSeg> getByBlockIds(List<String> blockIds) {
        if (CollectionUtils.isEmpty(blockIds)) {
            return Collections.emptyList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<StoreDocSeg>()
                .in(StoreDocSeg::getBlockId, blockIds));
    }


    private List<StoreDocSeg> getByDocIds(Collection<Long> ids) {
        return baseMapper.selectList(new LambdaQueryWrapper<StoreDocSeg>().in(StoreDocSeg::getDocId, ids));

    }
}
