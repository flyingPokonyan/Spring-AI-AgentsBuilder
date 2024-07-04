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
import com.asiainfo.aiagent.app.domain.bo.ChatRecordsBo;
import com.asiainfo.aiagent.app.domain.vo.ChatRecordsVo;
import com.asiainfo.aiagent.app.domain.ChatRecords;
import com.asiainfo.aiagent.app.mapper.ChatRecordsMapper;
import com.asiainfo.aiagent.app.service.IChatRecordsService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 对话记录Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@RequiredArgsConstructor
@Service
public class ChatRecordsServiceImpl implements IChatRecordsService {

    private final ChatRecordsMapper baseMapper;

    /**
     * 查询对话记录
     */
    @Override
    public ChatRecordsVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询对话记录列表
     */
    @Override
    public TableDataInfo<ChatRecordsVo> queryPageList(ChatRecordsBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ChatRecords> lqw = buildQueryWrapper(bo);
        Page<ChatRecordsVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询对话记录列表
     */
    @Override
    public List<ChatRecordsVo> queryList(ChatRecordsBo bo) {
        LambdaQueryWrapper<ChatRecords> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ChatRecords> buildQueryWrapper(ChatRecordsBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ChatRecords> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getChatContent()), ChatRecords::getChatContent, bo.getChatContent());
        lqw.eq(StringUtils.isNotBlank(bo.getMedias()), ChatRecords::getMedias, bo.getMedias());
        lqw.eq(StringUtils.isNotBlank(bo.getFrom()), ChatRecords::getFrom, bo.getFrom());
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
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
