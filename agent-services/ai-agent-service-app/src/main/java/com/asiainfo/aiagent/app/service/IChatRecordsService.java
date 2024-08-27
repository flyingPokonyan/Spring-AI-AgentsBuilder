package com.asiainfo.aiagent.app.service;

import com.asiainfo.aiagent.app.domain.ChatRecords;
import com.asiainfo.aiagent.app.domain.dto.ImportDocDto;
import com.asiainfo.aiagent.app.domain.vo.ChatRecordsVo;
import com.asiainfo.aiagent.app.domain.bo.ChatRecordsBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Collection;
import java.util.List;

/**
 * 对话记录Service接口
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
public interface IChatRecordsService extends IService<ChatRecords> {

    /**
     * 查询对话记录
     */
    ChatRecordsVo queryById(Long id);

    /**
     * 查询对话记录列表
     */
    TableDataInfo<ChatRecordsVo> queryPageList(ChatRecordsBo bo, PageQuery pageQuery);

    /**
     * 查询对话记录列表
     */
    List<ChatRecordsVo> queryList(ChatRecordsBo bo);

    /**
     * 新增对话记录
     */
    Boolean insertByBo(ChatRecordsBo bo);

    /**
     * 修改对话记录
     */
    Boolean updateByBo(ChatRecordsBo bo);

    /**
     * 校验并批量删除对话记录信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<ChatRecords> getLastBySessionId(String sessionId, int lastN);

    Boolean deleteBySessionIds(Collection<Long> sessionIds);

    List<ChatRecords> getBySessionIds(Collection<Long> sessionIds);

    ChatRecordsVo importDoc(ImportDocDto dto);
}
