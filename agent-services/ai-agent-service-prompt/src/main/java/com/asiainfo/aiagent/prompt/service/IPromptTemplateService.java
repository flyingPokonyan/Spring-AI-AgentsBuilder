package com.asiainfo.aiagent.prompt.service;

import com.asiainfo.aiagent.prompt.domain.PromptTemplate;
import com.asiainfo.aiagent.prompt.domain.vo.PromptTemplateVo;
import com.asiainfo.aiagent.prompt.domain.bo.PromptTemplateBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 提示词模版Service接口
 *
 * @author Yang Chao
 * @date 2024-07-01
 */
public interface IPromptTemplateService {

    /**
     * 查询提示词模版
     */
    PromptTemplateVo queryById(Long id);

    /**
     * 查询提示词模版列表
     */
    TableDataInfo<PromptTemplateVo> queryPageList(PromptTemplateBo bo, PageQuery pageQuery);

    /**
     * 查询提示词模版列表
     */
    List<PromptTemplateVo> queryList(PromptTemplateBo bo);

    /**
     * 新增提示词模版
     */
    Boolean insertByBo(PromptTemplateBo bo);

    /**
     * 修改提示词模版
     */
    Boolean updateByBo(PromptTemplateBo bo);

    /**
     * 校验并批量删除提示词模版信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
