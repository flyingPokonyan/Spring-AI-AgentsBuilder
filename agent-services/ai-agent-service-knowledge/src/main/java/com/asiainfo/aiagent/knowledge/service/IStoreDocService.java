package com.asiainfo.aiagent.knowledge.service;

import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocBo;
import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Collection;
import java.util.List;

/**
 * 知识库文档Service接口
 *
 * @author Yang chao
 * @date 2024-06-25
 */
public interface IStoreDocService {

    /**
     * 查询知识库文档
     */
    StoreDocVo queryById(Long id);

    /**
     * 查询知识库文档列表
     */
    TableDataInfo<StoreDocVo> queryPageList(StoreDocBo bo, PageQuery pageQuery);

    /**
     * 查询知识库文档列表
     */
    List<StoreDocVo> queryList(StoreDocBo bo);

    /**
     * 新增知识库文档
     */
    Boolean insertByBo(StoreDocBo bo);

    /**
     * 修改知识库文档
     */
    Boolean updateByBo(StoreDocBo bo);

    /**
     * 校验并批量删除知识库文档信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean insertBatchByBo(List<StoreDocBo> docList);

    Boolean deletByKnowledgeIds(Collection<Long> konwledgeIds);

    void templateExport(HttpServletResponse response);


    List<StoreDocVo> getVoByIds(List<Long> docIds);

    List<StoreDocVo> split(String strategy, SplitDto dto);

    void export(Long id, HttpServletResponse response);
}
