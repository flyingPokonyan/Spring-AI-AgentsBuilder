package com.asiainfo.aiagent.knowledge.service;

import com.asiainfo.aiagent.knowledge.domain.AppChatRecordsDocs;
import com.asiainfo.aiagent.knowledge.domain.bo.ChatRecordsDocsBo;
import com.asiainfo.aiagent.knowledge.domain.vo.ChatRecordsDocsVo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 反馈关联文档Service接口
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
public interface IAppChatRecordsDocsService {

    /**
     * 查询反馈关联文档
     */
    ChatRecordsDocsVo queryById(Long id);

    /**
     * 查询反馈关联文档列表
     */
    TableDataInfo<ChatRecordsDocsVo> queryPageList(ChatRecordsDocsBo bo, PageQuery pageQuery);

    /**
     * 查询反馈关联文档列表
     */
    List<ChatRecordsDocsVo> queryList(ChatRecordsDocsBo bo);

    /**
     * 新增反馈关联文档
     */
    Boolean insertByBo(ChatRecordsDocsBo bo);

    /**
     * 修改反馈关联文档
     */
    Boolean updateByBo(ChatRecordsDocsBo bo);

    /**
     * 校验并批量删除反馈关联文档信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<AppChatRecordsDocs> getByRecordIds(Collection<Long> recordIds);

    List<ChatRecordsDocsVo> getVoByRecordIds(Collection<Long> recordIds);

    Boolean deleteByRecordIds(Collection<Long> recordIds);


    Boolean deleteBySegIds(Collection<Long> segIds);
}
