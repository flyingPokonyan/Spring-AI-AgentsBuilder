package com.asiainfo.aiagent.knowledge.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONUtil;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.common.rocketMQ.config.RocketMQConstants;
import com.asiainfo.aiagent.common.rocketMQ.service.MQProducer;
import com.asiainfo.aiagent.knowledge.constants.DocMetaData;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocBo;
import com.asiainfo.aiagent.knowledge.domain.dto.SearchDto;
import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.SearchVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.service.*;
import com.asiainfo.aiagent.knowledge.strategy.DocSearchStrategy;
import com.asiainfo.aiagent.knowledge.strategy.context.DocSearchContext;
import com.asiainfo.aiagent.knowledge.strategy.context.DocSplitContext;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreKnowledgeBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreKnowledgeVo;
import com.asiainfo.aiagent.knowledge.domain.StoreKnowledge;
import com.asiainfo.aiagent.knowledge.mapper.StoreKnowledgeMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.print.Doc;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.ai.vectorstore.MilvusVectorStore.DISTANCE_FIELD_NAME;

/**
 * 知识库Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@RequiredArgsConstructor
@Service
public class StoreKnowledgeServiceImpl implements IStoreKnowledgeService {

    private final StoreKnowledgeMapper baseMapper;

    private final IStoreDocService storeDocService;

    private final IStoreDocSegService storeSegService;

    private final DocSplitContext docSplitContext;

    private final DocSearchContext docSearchContext;

    private final MQProducer mpProducer;

    private final IStoreQuestionService questionService;

    private final IAppKnowledgeService appKnowledgeService;

    /**
     * 查询知识库
     */
    @Override
    public StoreKnowledgeVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询知识库列表
     */
    @Override
    public TableDataInfo<StoreKnowledgeVo> queryPageList(StoreKnowledgeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<StoreKnowledge> lqw = buildQueryWrapper(bo);

        Page<StoreKnowledgeVo> result = baseMapper.selectKonwledgeVoPage(pageQuery.build(), lqw);

        return TableDataInfo.build(result);
    }

    /**
     * 查询知识库列表
     */
    @Override
    public List<StoreKnowledgeVo> queryList(StoreKnowledgeBo bo) {
        LambdaQueryWrapper<StoreKnowledge> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<StoreKnowledge> buildQueryWrapper(StoreKnowledgeBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<StoreKnowledge> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), StoreKnowledge::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getDescr()), StoreKnowledge::getDescr, bo.getDescr());
        lqw.eq(bo.getType()!=null, StoreKnowledge::getType, bo.getType());
        return lqw;
    }

    /**
     * 新增知识库
     */
    @Override
    @Transactional
    public StoreKnowledgeVo insertByBo(StoreKnowledgeBo bo) {
        StoreKnowledge add = MapstructUtils.convert(bo, StoreKnowledge.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }

        bo.getDocuments().forEach(doc -> {
            doc.setKnowledgeId(add.getId());
            doc.setType(bo.getDocType());
            doc.setSegTitleAsQuestion(bo.getSegTitleAsQuestion());
        });
        // 添加文档与文档段
        storeDocService.insertBatchByBo(bo.getDocuments());

        StoreKnowledgeVo knowledgeVo = BeanUtil.toBean(bo, StoreKnowledgeVo.class);
        knowledgeVo.setDocCount(bo.getDocuments().size());
        knowledgeVo.setSegCount(bo.getDocuments().stream().mapToInt(item -> item.getDocuments().size()).sum());
        knowledgeVo.setCharCount(bo.getDocuments().stream().mapToLong(item -> item.getDocuments().stream().mapToLong(doc -> doc.getCharCount()).sum()).sum());
        return knowledgeVo;
    }

    @Override
    @Transactional
    public StoreKnowledgeVo insertQaByBo(StoreKnowledgeBo bo) {
        Assert.notEmpty(bo.getFile(),"文件不能为空");

        List<StoreDocVo> voList = docSplitContext.getService(SplitType.DEFAULT_QA.getDocType(),
                        () -> new ServiceException("暂不支持此拆分策略"))
                .split(SplitDto.builder()
                        .file(bo.getFile())
                        .splitStrategy(SplitType.DEFAULT_QA.getDocType()).build());

        List<StoreDocBo> boList = voList.stream().map(item -> JSONUtil.parseObj(JSONUtil.toJsonStr(item)).toBean(StoreDocBo.class)).collect(Collectors.toList());
        bo.setDocType(SplitType.DEFAULT_QA.getDocType());
        bo.setDocuments(boList);
        insertByBo(bo);


        StoreKnowledgeVo knowledgeVo = BeanUtil.toBean(bo, StoreKnowledgeVo.class);
        knowledgeVo.setDocuments(voList);
        knowledgeVo.setDocCount(voList.size());
        knowledgeVo.setSegCount(voList.stream().mapToInt(item -> item.getDocuments().size()).sum());
        knowledgeVo.setCharCount(voList.stream().mapToLong(item -> item.getDocuments().stream().mapToLong(doc -> doc.getCharCount()).sum()).sum());

        return knowledgeVo;
    }

    @Override
    public List<SearchVo> search(SearchDto dto) {

        if (CollectionUtils.isEmpty(dto.getKnowledgeIds())){
            dto.setKnowledgeIds(List.of(dto.getKnowledgeId()));
        }

        DocSearchStrategy strategy = docSearchContext.getService(dto.getSearchMode(), () -> new ServiceException("暂不支持此检索模式" + dto.getSearchMode()));


        List<Document> documents = DocUtil.distinct(strategy.search(dto));

        Map<String, Float> segIdMap = documents.stream().collect(Collectors.toMap(k -> (String) k.getMetadata().get(DocMetaData.METADATA_SEGMENT_ID), v -> (Float) v.getMetadata().get(DISTANCE_FIELD_NAME)));

        List<Long> segIds = segIdMap.keySet().stream().map(Long::valueOf).collect(Collectors.toList());
        List<StoreDocSegVo> docSegVos = storeSegService.getVoByIds(segIds);

        return docSegVos.stream().map(seg->{
            SearchVo searchVo = BeanUtil.toBean(seg, SearchVo.class);
            BigDecimal decimal = BigDecimal.valueOf((1 - segIdMap.get(seg.getId().toString())));
            searchVo.setSimilarity(decimal.setScale(2, RoundingMode.HALF_UP).doubleValue());
            return searchVo;
        }).sorted(Comparator.comparing(SearchVo::getSimilarity).reversed()).collect(Collectors.toList());

    }

    @Override
    public List<StoreKnowledgeVo> getVoByIds(List<Long> knowledgeIds) {
        if (CollectionUtils.isEmpty(knowledgeIds)){
            return Collections.emptyList();
        }
        return baseMapper.selectVoList(new LambdaQueryWrapper<StoreKnowledge>()
                .in(StoreKnowledge::getId, knowledgeIds));
    }

    /**
     * 修改知识库
     */
    @Override
    public Boolean updateByBo(StoreKnowledgeBo bo) {
        StoreKnowledge update = MapstructUtils.convert(bo, StoreKnowledge.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(StoreKnowledge entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除知识库
     */
    @Override
    @Transactional
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        if (CollectionUtils.isEmpty(ids)){
            return true;
        }

        appKnowledgeService.deleteByKnowledgeIds(ids);

        // 删除所有问题
        questionService.deleteByKnowledgeIds(ids);

        // 删除文档和文档块

        storeDocService.deletByKnowledgeIds(ids);

        baseMapper.deleteBatchIds(ids);

        return true;
    }


}
