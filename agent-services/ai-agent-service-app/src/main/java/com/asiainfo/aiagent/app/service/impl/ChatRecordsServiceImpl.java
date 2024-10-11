package com.asiainfo.aiagent.app.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.app.domain.dto.ImportDocDto;
import com.asiainfo.aiagent.app.domain.vo.ChatRecordsDocsVo;
import com.asiainfo.aiagent.app.mapper.AppMapper;
import com.asiainfo.aiagent.app.service.IChatRecordsDocsService;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocSegBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreKnowledgeVo;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.knowledge.service.IStoreDocService;
import com.asiainfo.aiagent.knowledge.service.IStoreKnowledgeService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.app.domain.bo.ChatRecordsBo;
import com.asiainfo.aiagent.app.domain.vo.ChatRecordsVo;
import com.asiainfo.aiagent.app.domain.ChatRecords;
import com.asiainfo.aiagent.app.mapper.ChatRecordsMapper;
import com.asiainfo.aiagent.app.service.IChatRecordsService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

/**
 * 对话记录Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@RequiredArgsConstructor
@Service
public class ChatRecordsServiceImpl extends ServiceImpl<ChatRecordsMapper, ChatRecords> implements IChatRecordsService {

    private final ChatRecordsMapper baseMapper;

    private final AppMapper appMapper;

    private final IChatRecordsDocsService chatRecordsDocsService;

    private final IStoreDocSegService docSegService;

    private final IStoreKnowledgeService knowledgeService;

    private final ThreadPoolTaskExecutor taskExecutor;

    /**
     * 查询对话记录
     */
    @Override
    public ChatRecordsVo queryById(Long id){
        ChatRecordsVo chatRecordsVo = baseMapper.selectVoById(id);

        List<ChatRecordsDocsVo> recordsDocs = chatRecordsDocsService.getVoByRecordIds(List.of(id));

        Map<String, ChatRecordsDocsVo> chatRecordsDocsVoMap = recordsDocs.stream().collect(Collectors.toMap(k -> k.getChatId() + "_" + k.getSegId(), v -> v, (v1, v2) -> v1.getSimilarity() > v2.getSimilarity() ? v1 : v2));

        List<Long> segIds =
                recordsDocs.stream().map(ChatRecordsDocsVo::getSegId)
                .collect(Collectors.toList());

        List<Long> knowledgeIds =
                recordsDocs.stream().map(ChatRecordsDocsVo::getKnowledgeId)
                        .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(segIds)){
            List<StoreDocSegVo> docSegVos = docSegService.getVoByIds(segIds)
            .stream().map(item->{
                item.setSimilarity(chatRecordsDocsVoMap.get(id + "_" + item.getId()).getSimilarity());
                return item;
            }).sorted(Comparator.comparing(StoreDocSegVo::getSimilarity).reversed())
                    .collect(Collectors.toList());

            List<StoreKnowledgeVo> knowledgeVos = knowledgeService.getVoByIds(knowledgeIds);

            chatRecordsVo.setHitDocs(docSegVos);
            chatRecordsVo.setHitKnowledges(CollUtil.distinct(knowledgeVos));
        }
        return chatRecordsVo;
    }

    /**
     * 查询对话记录列表
     */
    @Override
    public TableDataInfo<ChatRecordsVo> queryPageList(ChatRecordsBo bo, PageQuery pageQuery) {
        QueryWrapper<ChatRecords> qw = buildQueryWrapper(bo);


        Page<ChatRecordsVo> result = baseMapper.getVoPage(pageQuery.build(), qw);

        List<ChatRecordsVo> chatRecordsVos = result.getRecords();

        if (CollectionUtils.isEmpty(chatRecordsVos)){
            return TableDataInfo.build(result);
        }

        CompletableFuture<App> appFuture = CompletableFuture.supplyAsync(() -> {
            return appMapper.selectById(chatRecordsVos.get(0).getAppId());
        },taskExecutor);

        List<Long> recordIds = chatRecordsVos.stream().map(ChatRecordsVo::getId).collect(Collectors.toList());

        List<ChatRecordsDocsVo> chatRecordsDocs = chatRecordsDocsService.getVoByRecordIds(recordIds);

        List<Long> segIdList = chatRecordsDocs.stream().map(ChatRecordsDocsVo::getSegId).collect(Collectors.toList());

        List<Long> knowledgeIdList = chatRecordsDocs.stream().map(ChatRecordsDocsVo::getKnowledgeId).collect(Collectors.toList());


        for (ChatRecordsVo recordsVo : chatRecordsVos) {
            try {
                App app = appFuture.get();
                String contactTemplate = org.springframework.util.StringUtils.hasText(app.getContact()) ?System.lineSeparator() + "> " + app.getContact() : "";
                recordsVo.setContact(app.getContact());
                recordsVo.setAnswer(recordsVo.getAnswer() + contactTemplate);
            } catch (Exception e) {
                log.error("获取应用联系人信息异常");
            }
        }

        if (!CollectionUtils.isEmpty(segIdList)){

            Map<Long, StoreDocSegVo> segVoMap = docSegService.getVoByIds(segIdList).stream().collect(Collectors.toMap(StoreDocSegVo::getId, v -> v));

            Map<Long, StoreKnowledgeVo> knowledgeVoMap = knowledgeService.getVoByIds(knowledgeIdList).stream().collect(Collectors.toMap(StoreKnowledgeVo::getId, v -> v));

            for (ChatRecordsDocsVo recordsDocsVo : chatRecordsDocs) {
                StoreDocSegVo docSegVo = segVoMap.get(recordsDocsVo.getSegId());
                if (docSegVo!=null) {
                    docSegVo.setSimilarity(recordsDocsVo.getSimilarity());
                    recordsDocsVo.setHitDoc(docSegVo);
                }

                recordsDocsVo.setHitKnowledge(knowledgeVoMap.get(recordsDocsVo.getKnowledgeId()));
            }
            Map<Long, List<ChatRecordsDocsVo>> recordDocMap = chatRecordsDocs.stream().collect(Collectors.groupingBy(ChatRecordsDocsVo::getChatId));


            for (ChatRecordsVo recordsVo : chatRecordsVos) {
                List<ChatRecordsDocsVo> recordsDocsVos = recordDocMap.get(recordsVo.getId());
                if (CollectionUtils.isEmpty(recordsDocsVos)){
                    continue;
                }
                recordsVo.setHitKnowledges(CollUtil.distinct(recordsDocsVos.stream().map(ChatRecordsDocsVo::getHitKnowledge).collect(Collectors.toList())));
                recordsVo.setHitDocs(recordsDocsVos.stream().map(ChatRecordsDocsVo::getHitDoc).sorted(Comparator.comparing(StoreDocSegVo::getSimilarity).reversed()).collect(Collectors.toList()));
            }
        }
        return TableDataInfo.build(result);
    }

    /**
     * 查询对话记录列表
     */
    @Override
    public List<ChatRecordsVo> queryList(ChatRecordsBo bo) {
        LambdaQueryWrapper<ChatRecords> lqw = buildLambdaQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private QueryWrapper<ChatRecords> buildQueryWrapper(ChatRecordsBo bo) {

        Map<String, Object> params = bo.getParams();
        QueryWrapper<ChatRecords> qw = Wrappers.query();
        qw.eq(StringUtils.isNotBlank(bo.getSessionId()), "acr.session_id", bo.getSessionId());
        qw.eq(bo.getAppId()!=null, "acr.app_id", bo.getAppId());
        qw.eq(bo.getUseful()!=null, "acr.useful", bo.getUseful());
        qw.eq(bo.getStatus()!=null, "acr.status", bo.getStatus());
        qw.eq(bo.getCreateBy()!=null, "acr.create_by", bo.getCreateBy());
        qw.like(StringUtils.isNotBlank(bo.getQuestion()), "acr.question", bo.getQuestion());
        return qw;
    }

    private LambdaQueryWrapper<ChatRecords> buildLambdaQueryWrapper(ChatRecordsBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ChatRecords> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getMedias()), ChatRecords::getMedias, bo.getMedias());
        lqw.eq(StringUtils.isNotBlank(bo.getSessionId()), ChatRecords::getSessionId, bo.getSessionId());
        return lqw;
    }

    /**
     * 新增对话记录
     */
    @Override
    public Boolean insertByBo(ChatRecordsBo bo) {
        ChatRecords add = MapstructUtils.convert(bo, ChatRecords.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改对话记录
     */
    @Override
    public Boolean updateByBo(ChatRecordsBo bo) {
        ChatRecords update = MapstructUtils.convert(bo, ChatRecords.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ChatRecords entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除对话记录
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
        // 删除关联文档记录
        chatRecordsDocsService.deleteByRecordIds(ids);
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<ChatRecords> getLastBySessionId(String sessionId, int lastN) {
        return baseMapper.selectList(new LambdaQueryWrapper<ChatRecords>()
                .eq(ChatRecords::getSessionId, sessionId)
                .orderByDesc(ChatRecords::getCreateTime)
                .last("limit " + lastN));

    }

    @Override
    @Transactional
    public Boolean deleteBySessionIds(Collection<Long> sessionIds) {
        List<Long> ids = getBySessionIds(sessionIds).stream().map(ChatRecords::getId).collect(Collectors.toList());
        return deleteWithValidByIds(ids,true);
    }

    @Override
    public List<ChatRecords> getBySessionIds(Collection<Long> sessionIds) {
        if (CollectionUtils.isEmpty(sessionIds)){
            return Collections.emptyList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<ChatRecords>()
                .in(ChatRecords::getSessionId,sessionIds));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatRecordsVo importDoc(ImportDocDto dto) {

        baseMapper.updateById(ChatRecords.builder()
                .id(dto.getRecordId())
                .imported(EnableStatus.ENABLE.getCode()).build());

        dto.setContent(Optional.ofNullable(dto.getQuestion()).orElse(dto.getTitle())+System.lineSeparator()+dto.getContent());
        dto.setSegTitleAsQuestion(true);

        docSegService.insertByBo(BeanUtil.toBean(dto, StoreDocSegBo.class));
        return queryById(dto.getRecordId());
    }
}
