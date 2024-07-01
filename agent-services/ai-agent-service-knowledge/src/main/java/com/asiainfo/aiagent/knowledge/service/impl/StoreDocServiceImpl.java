package com.asiainfo.aiagent.knowledge.service.impl;

import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.domain.StoreDoc;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 知识库文档Service业务层处理
 *
 * @author Yang chao
 * @date 2024-06-25
 */
@RequiredArgsConstructor
@Service
public class StoreDocServiceImpl implements IStoreDocService {

    private final StoreDocMapper baseMapper;

    private final IStoreDocSegService storeDocSegService;

    private final VectorStore vectorStore;

    /**
     * 查询知识库文档
     */
    @Override
    public StoreDocVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询知识库文档列表
     */
    @Override
    public TableDataInfo<StoreDocVo> queryPageList(StoreDocBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<StoreDoc> lqw = buildQueryWrapper(bo);
        Page<StoreDocVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询知识库文档列表
     */
    @Override
    public List<StoreDocVo> queryList(StoreDocBo bo) {
        LambdaQueryWrapper<StoreDoc> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<StoreDoc> buildQueryWrapper(StoreDocBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<StoreDoc> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getTitle()), StoreDoc::getTitle, bo.getTitle());
        lqw.eq(bo.getStatus() != null, StoreDoc::getStatus, bo.getStatus());
        lqw.eq(bo.getEnabled() != null, StoreDoc::getEnabled, bo.getEnabled());
        lqw.eq(StringUtils.isNotBlank(bo.getDealMethod()), StoreDoc::getDealMethod, bo.getDealMethod());
        lqw.eq(StringUtils.isNotBlank(bo.getDescr()), StoreDoc::getDescr, bo.getDescr());
        return lqw;
    }

    /**
     * 新增知识库文档
     */
    @Override
    @Transactional
    public Boolean insertByBo(StoreDocBo bo) {
        StoreDoc add = MapstructUtils.convert(bo, StoreDoc.class);
        validEntityBeforeSave(add);

        // 存储文档
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }

        // 存储到向量库
        vectorStore.add(DocUtil.storeDocSeg2Documents(bo.getSegList(),bo.getId()));

        // 默认值
        bo.getSegList().forEach(item->{
            item.setDocId(bo.getId());
            item.setEnabled(EnableStatus.ENABLE.getCode());
        });


        return flag && storeDocSegService.saveBatch(bo.getSegList());
    }

    /**
     * 修改知识库文档
     */
    @Override
    public Boolean updateByBo(StoreDocBo bo) {
        StoreDoc update = MapstructUtils.convert(bo, StoreDoc.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(StoreDoc entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除知识库文档
     */
    @Override
    @Transactional
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }

        storeDocSegService.deleteByDocId(ids);

        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
