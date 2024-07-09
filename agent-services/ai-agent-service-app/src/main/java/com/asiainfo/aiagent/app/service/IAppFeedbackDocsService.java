package com.asiainfo.aiagent.app.service;

import com.asiainfo.aiagent.app.domain.AppFeedbackDocs;
import com.asiainfo.aiagent.app.domain.vo.AppFeedbackDocsVo;
import com.asiainfo.aiagent.app.domain.bo.AppFeedbackDocsBo;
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
public interface IAppFeedbackDocsService {

    /**
     * 查询反馈关联文档
     */
    AppFeedbackDocsVo queryById(Long id);

    /**
     * 查询反馈关联文档列表
     */
    TableDataInfo<AppFeedbackDocsVo> queryPageList(AppFeedbackDocsBo bo, PageQuery pageQuery);

    /**
     * 查询反馈关联文档列表
     */
    List<AppFeedbackDocsVo> queryList(AppFeedbackDocsBo bo);

    /**
     * 新增反馈关联文档
     */
    Boolean insertByBo(AppFeedbackDocsBo bo);

    /**
     * 修改反馈关联文档
     */
    Boolean updateByBo(AppFeedbackDocsBo bo);

    /**
     * 校验并批量删除反馈关联文档信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
