package com.asiainfo.aiagent.app.service;

import com.asiainfo.aiagent.app.domain.QuestionCategory;
import com.asiainfo.aiagent.app.domain.vo.QuestionCategoryVo;
import com.asiainfo.aiagent.app.domain.bo.QuestionCategoryBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 问题类型Service接口
 *
 * @author Yang Chao
 * @date 2024-07-02
 */
public interface IQuestionCategoryService {

    /**
     * 查询问题类型
     */
    QuestionCategoryVo queryById(Long id);

    /**
     * 查询问题类型列表
     */
    TableDataInfo<QuestionCategoryVo> queryPageList(QuestionCategoryBo bo, PageQuery pageQuery);

    /**
     * 查询问题类型列表
     */
    List<QuestionCategoryVo> queryList(QuestionCategoryBo bo);

    /**
     * 新增问题类型
     */
    Boolean insertByBo(QuestionCategoryBo bo);

    /**
     * 修改问题类型
     */
    Boolean updateByBo(QuestionCategoryBo bo);

    /**
     * 校验并批量删除问题类型信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<QuestionCategory> getByAppIds(Collection<Long> appId);

    Boolean insertBatchByBo(List<QuestionCategoryBo> questionCategories);

    Boolean deleteByAppIds(Collection<Long> ids);
}
