package com.asiainfo.aiagent.knowledge.service;

import com.asiainfo.aiagent.knowledge.domain.StoreSegQuestion;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreSegQuestionVo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreSegQuestionBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 分段问题关联Service接口
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
public interface IStoreSegQuestionService {

    /**
     * 查询分段问题关联
     */
    StoreSegQuestionVo queryById(Long id);

    /**
     * 查询分段问题关联列表
     */
    TableDataInfo<StoreSegQuestionVo> queryPageList(StoreSegQuestionBo bo, PageQuery pageQuery);

    /**
     * 查询分段问题关联列表
     */
    List<StoreSegQuestionVo> queryList(StoreSegQuestionBo bo);

    /**
     * 新增分段问题关联
     */
    Boolean insertByBo(StoreSegQuestionBo bo);

    /**
     * 修改分段问题关联
     */
    Boolean updateByBo(StoreSegQuestionBo bo);

    /**
     * 校验并批量删除分段问题关联信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<StoreDocSegVo> getSegmentList(StoreSegQuestionBo bo, PageQuery pageQuery);

    Boolean addWithQuestion(StoreSegQuestionBo bo);

    Boolean addSegAndQuestion(List<StoreSegQuestionBo> segQuestionBoList);

    Boolean deleteById(Long id);

    List<StoreSegQuestion> getByQuestionIds(Collection<Long> questionIds);

    Boolean delete(StoreSegQuestionBo bo);

    Boolean deleteBySegIds(Collection<Long> segIds);
}
