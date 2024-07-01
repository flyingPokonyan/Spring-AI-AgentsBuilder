package com.asiainfo.aiagent.app.service;

import com.asiainfo.aiagent.app.domain.Feedback;
import com.asiainfo.aiagent.app.domain.dto.ResolveDto;
import com.asiainfo.aiagent.app.domain.vo.FeedbackVo;
import com.asiainfo.aiagent.app.domain.bo.FeedbackBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 反馈Service接口
 *
 * @author Yang Chao
 * @date 2024-06-26
 */
public interface IFeedbackService {

    /**
     * 查询反馈
     */
    FeedbackVo queryById(Long id);

    /**
     * 查询反馈列表
     */
    TableDataInfo<FeedbackVo> queryPageList(FeedbackBo bo, PageQuery pageQuery);

    /**
     * 查询反馈列表
     */
    List<FeedbackVo> queryList(FeedbackBo bo);

    /**
     * 新增反馈
     */
    Boolean insertByBo(FeedbackBo bo);

    /**
     * 修改反馈
     */
    Boolean updateByBo(FeedbackBo bo);

    /**
     * 校验并批量删除反馈信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    void resolve(ResolveDto dto);
}
