package com.asiainfo.aiagent.knowledge.service;

import com.asiainfo.aiagent.knowledge.domain.AppKnowledge;
import com.asiainfo.aiagent.knowledge.domain.vo.AppKnowledgeVo;
import com.asiainfo.aiagent.knowledge.domain.bo.AppKnowledgeBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Collection;
import java.util.List;

/**
 * 应用知识库关联Service接口
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
public interface IAppKnowledgeService extends IService<AppKnowledge> {

    /**
     * 查询应用知识库关联
     */
    AppKnowledgeVo queryById(Long id);

    /**
     * 查询应用知识库关联列表
     */
    TableDataInfo<AppKnowledgeVo> queryPageList(AppKnowledgeBo bo, PageQuery pageQuery);

    /**
     * 查询应用知识库关联列表
     */
    List<AppKnowledgeVo> queryList(AppKnowledgeBo bo);

    /**
     * 新增应用知识库关联
     */
    Boolean insertByBo(AppKnowledgeBo bo);

    /**
     * 修改应用知识库关联
     */
    Boolean updateByBo(AppKnowledgeBo bo);

    /**
     * 校验并批量删除应用知识库关联信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<AppKnowledge> getByAppIds(Collection<Long> appId);

    void deleteByAppIds(Collection<Long> ids);

    Boolean deleteByKnowledgeIds(Collection<Long> knowledgeIds);
}
