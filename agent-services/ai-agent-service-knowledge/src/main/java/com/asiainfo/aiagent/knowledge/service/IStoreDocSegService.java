package com.asiainfo.aiagent.knowledge.service;

import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocSegBo;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Collection;
import java.util.List;

/**
 * 文档片段Service接口
 *
 * @author Yang chao
 * @date 2024-06-25
 */
public interface IStoreDocSegService extends IService<StoreDocSeg> {

    /**
     * 查询文档片段
     */
    StoreDocSegVo queryById(Long id);

    /**
     * 查询文档片段列表
     */
    TableDataInfo<StoreDocSegVo> queryPageList(StoreDocSegBo bo, PageQuery pageQuery);

    /**
     * 查询文档片段列表
     */
    List<StoreDocSegVo> queryList(StoreDocSegBo bo);

    /**
     * 新增文档片段
     */
    Boolean insertByBo(StoreDocSegBo bo);

    /**
     * 修改文档片段
     */
    Boolean updateByBo(StoreDocSegBo bo);

    /**
     * 校验并批量删除文档片段信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean deleteByDocId(Collection<Long> ids);

    List<StoreDocSeg> getByBlockIds(List<String> blockIds);

    Boolean insertBatchByBo(List<StoreDocSegBo> segBoList);

    List<StoreDocSegVo> getVoByDocIds(List<Long> docIds);

    List<StoreDocSegVo> getVoByIds(Collection<Long> segIds);
}
