package com.asiainfo.aiagent.app.service.impl;

import com.asiainfo.aiagent.app.domain.ChatRecordsDocs;
import com.asiainfo.aiagent.app.domain.bo.ChatRecordsDocsBo;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.app.domain.vo.ChatRecordsDocsVo;
import com.asiainfo.aiagent.app.mapper.ChatRecordsDocsMapper;
import com.asiainfo.aiagent.app.service.IChatRecordsDocsService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 反馈关联文档Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@RequiredArgsConstructor
@Service
public class ChatRecordsDocsServiceImpl implements IChatRecordsDocsService {

    private final ChatRecordsDocsMapper baseMapper;

    /**
     * 查询反馈关联文档
     */
    @Override
    public ChatRecordsDocsVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询反馈关联文档列表
     */
    @Override
    public TableDataInfo<ChatRecordsDocsVo> queryPageList(ChatRecordsDocsBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ChatRecordsDocs> lqw = buildQueryWrapper(bo);
        Page<ChatRecordsDocsVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询反馈关联文档列表
     */
    @Override
    public List<ChatRecordsDocsVo> queryList(ChatRecordsDocsBo bo) {
        LambdaQueryWrapper<ChatRecordsDocs> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ChatRecordsDocs> buildQueryWrapper(ChatRecordsDocsBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ChatRecordsDocs> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getSegId() != null, ChatRecordsDocs::getSegId, bo.getSegId());
        lqw.eq(bo.getKnowledgeId() != null, ChatRecordsDocs::getKnowledgeId, bo.getKnowledgeId());
        lqw.eq(bo.getDocId() != null, ChatRecordsDocs::getDocId, bo.getDocId());
        lqw.eq(bo.getChatId() != null, ChatRecordsDocs::getChatId, bo.getChatId());
        return lqw;
    }

    /**
     * 新增反馈关联文档
     */
    @Override
    public Boolean insertByBo(ChatRecordsDocsBo bo) {
        ChatRecordsDocs add = MapstructUtils.convert(bo, ChatRecordsDocs.class);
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
    public Boolean updateByBo(ChatRecordsDocsBo bo) {
        ChatRecordsDocs update = MapstructUtils.convert(bo, ChatRecordsDocs.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ChatRecordsDocs entity){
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
        if (CollectionUtils.isEmpty(ids)){
            return true;
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<ChatRecordsDocs> getByRecordIds(Collection<Long> recordIds) {
        if (CollectionUtils.isEmpty(recordIds)){
            return Collections.emptyList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<ChatRecordsDocs>()
                .in(ChatRecordsDocs::getChatId,recordIds));
    }

    @Override
    public List<ChatRecordsDocsVo> getVoByRecordIds(Collection<Long> recordIds) {
        if (CollectionUtils.isEmpty(recordIds)){
            return Collections.emptyList();
        }
        return baseMapper.selectVoList(new LambdaQueryWrapper<ChatRecordsDocs>()
                .in(ChatRecordsDocs::getChatId,recordIds));
    }

    @Override
    public Boolean deleteByRecordIds(Collection<Long> recordIds) {
        List<Long> ids = getByRecordIds(recordIds).stream().map(ChatRecordsDocs::getId).collect(Collectors.toList());
        return deleteWithValidByIds(ids,true);
    }
}
