package com.asiainfo.aiagent.app.service;

import com.asiainfo.aiagent.app.domain.ChatSession;
import com.asiainfo.aiagent.app.domain.vo.ChatSessionVo;
import com.asiainfo.aiagent.app.domain.bo.ChatSessionBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 会话Service接口
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
public interface IChatSessionService {

    /**
     * 查询会话
     */
    ChatSessionVo queryById(Long id);

    /**
     * 查询会话列表
     */
    TableDataInfo<ChatSessionVo> queryPageList(ChatSessionBo bo, PageQuery pageQuery);

    /**
     * 查询会话列表
     */
    List<ChatSessionVo> queryList(ChatSessionBo bo);

    /**
     * 新增会话
     */
    Boolean insertByBo(ChatSessionBo bo);

    /**
     * 修改会话
     */
    Boolean updateByBo(ChatSessionBo bo);

    /**
     * 校验并批量删除会话信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean deleteByAppIds(Collection<Long> appIds);

    List<ChatSession> getByAppIds(Collection<Long> appIds);

}
