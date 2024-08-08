package com.asiainfo.aiagent.app.service.impl;

import com.asiainfo.aiagent.app.service.IChatRecordsService;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.app.domain.bo.ChatSessionBo;
import com.asiainfo.aiagent.app.domain.vo.ChatSessionVo;
import com.asiainfo.aiagent.app.domain.ChatSession;
import com.asiainfo.aiagent.app.mapper.ChatSessionMapper;
import com.asiainfo.aiagent.app.service.IChatSessionService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 会话Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@RequiredArgsConstructor
@Service
public class ChatSessionServiceImpl implements IChatSessionService {

    private final ChatSessionMapper baseMapper;

    private final IChatRecordsService chatRecordsService;

    /**
     * 查询会话
     */
    @Override
    public ChatSessionVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询会话列表
     */
    @Override
    public TableDataInfo<ChatSessionVo> queryPageList(ChatSessionBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ChatSession> lqw = buildQueryWrapper(bo);
        Page<ChatSessionVo> result = baseMapper.getVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询会话列表
     */
    @Override
    public List<ChatSessionVo> queryList(ChatSessionBo bo) {
        LambdaQueryWrapper<ChatSession> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ChatSession> buildQueryWrapper(ChatSessionBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ChatSession> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), ChatSession::getName, bo.getName());
        lqw.eq(bo.getAppId() != null, ChatSession::getAppId, bo.getAppId());
        lqw.eq(bo.getCreateBy() != null, ChatSession::getCreateBy, bo.getCreateBy());
        lqw.like(!StringUtils.isEmpty(bo.getName()), ChatSession::getName, bo.getName());
        lqw.eq(!StringUtils.isEmpty(bo.getType()), ChatSession::getType, bo.getType());
        lqw.orderByDesc(ChatSession::getCreateTime);
        return lqw;
    }

    /**
     * 新增会话
     */
    @Override
    public Boolean insertByBo(ChatSessionBo bo) {
        ChatSession add = MapstructUtils.convert(bo, ChatSession.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改会话
     */
    @Override
    public Boolean updateByBo(ChatSessionBo bo) {
        ChatSession update = MapstructUtils.convert(bo, ChatSession.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ChatSession entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除会话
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
        // 删除对话记录
        chatRecordsService.deleteBySessionIds(ids);
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    @Transactional
    public Boolean deleteByAppIds(Collection<Long> appIds) {
        List<Long> ids = getByAppIds(appIds).stream().map(ChatSession::getId).collect(Collectors.toList());

        return deleteWithValidByIds(ids, true);
    }

    @Override
    public List<ChatSession> getByAppIds(Collection<Long> appIds) {
        if (CollectionUtils.isEmpty(appIds)){
            return Collections.emptyList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<ChatSession>()
                .in(ChatSession::getAppId,appIds));
    }
}
