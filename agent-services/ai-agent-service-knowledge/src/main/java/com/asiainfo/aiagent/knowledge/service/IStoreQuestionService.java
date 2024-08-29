package com.asiainfo.aiagent.knowledge.service;

import com.asiainfo.aiagent.knowledge.domain.StoreQuestion;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreQuestionVo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreQuestionBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 问题Service接口
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
public interface IStoreQuestionService {

    /**
     * 查询问题
     */
    StoreQuestionVo queryById(Long id);

    /**
     * 查询问题列表
     */
    TableDataInfo<StoreQuestionVo> queryPageList(StoreQuestionBo bo, PageQuery pageQuery);

    /**
     * 查询问题列表
     */
    List<StoreQuestionVo> queryList(StoreQuestionBo bo);

    /**
     * 新增问题
     */
    Boolean insertByBo(StoreQuestionBo bo);

    /**
     * 修改问题
     */
    Boolean updateByBo(StoreQuestionBo bo);

    /**
     * 校验并批量删除问题信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean deleteByKnowledgeIds(Collection<Long> knowledgeIds);
}
