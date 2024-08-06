package com.asiainfo.aiagent.knowledge.service;

import com.asiainfo.aiagent.knowledge.domain.StoreKnowledge;
import com.asiainfo.aiagent.knowledge.domain.dto.SearchDto;
import com.asiainfo.aiagent.knowledge.domain.vo.SearchVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreKnowledgeVo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreKnowledgeBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 知识库Service接口
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
public interface IStoreKnowledgeService {

    /**
     * 查询知识库
     */
    StoreKnowledgeVo queryById(Long id);

    /**
     * 查询知识库列表
     */
    TableDataInfo<StoreKnowledgeVo> queryPageList(StoreKnowledgeBo bo, PageQuery pageQuery);

    /**
     * 查询知识库列表
     */
    List<StoreKnowledgeVo> queryList(StoreKnowledgeBo bo);

    /**
     * 新增知识库
     */
    StoreKnowledgeVo insertByBo(StoreKnowledgeBo bo);

    /**
     * 修改知识库
     */
    Boolean updateByBo(StoreKnowledgeBo bo);

    /**
     * 校验并批量删除知识库信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    StoreKnowledgeVo insertQaByBo(StoreKnowledgeBo bo);

    List<SearchVo> search(SearchDto dto);

    List<StoreKnowledgeVo> getVoByIds(List<Long> knowledgeIds);
}
