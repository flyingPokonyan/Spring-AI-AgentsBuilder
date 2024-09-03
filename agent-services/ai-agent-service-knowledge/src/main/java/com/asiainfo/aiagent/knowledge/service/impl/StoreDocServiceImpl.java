package com.asiainfo.aiagent.knowledge.service.impl;

import cn.hutool.core.io.BufferUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.stream.StreamUtil;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocSegBo;
import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.knowledge.strategy.context.DocSplitContext;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.jboss.marshalling.ByteInputStream;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocBo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.domain.StoreDoc;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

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
        Page<StoreDocVo> result = baseMapper.selectDocVoPage(pageQuery.build(), lqw);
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
        lqw.like(StringUtils.isNotBlank(bo.getTitle()), StoreDoc::getTitle, bo.getTitle());
        lqw.eq(bo.getStatus() != null, StoreDoc::getStatus, bo.getStatus());
        lqw.eq(bo.getEnabled() != null, StoreDoc::getEnabled, bo.getEnabled());
        lqw.eq(StringUtils.isNotBlank(bo.getDealMethod()), StoreDoc::getDealMethod, bo.getDealMethod());
        lqw.eq(bo.getKnowledgeId()!=null, StoreDoc::getKnowledgeId, bo.getKnowledgeId());
        lqw.eq(StringUtils.isNotBlank(bo.getDescr()), StoreDoc::getDescr, bo.getDescr());
        return lqw;
    }
    @Override
    @Transactional
    public Boolean insertBatchByBo(List<StoreDocBo> docList) {
        List<StoreDoc> list = docList.stream().map(docBo -> MapstructUtils.convert(docBo, StoreDoc.class)).collect(Collectors.toList());

        list.forEach(doc->{
            doc.setEnabled(EnableStatus.ENABLE.getCode());
            doc.setStatus(EnableStatus.ENABLE.getCode());
        });

        boolean save = baseMapper.insertBatch(list);

        List<StoreDocSegBo> segList = new ArrayList<>();

        if (save){
            for (int i = 0; i < docList.size(); i++) {
                Long id = list.get(i).getId();
                String docType = docList.get(i).getType();
                Long knowledgeId = docList.get(i).getKnowledgeId();
                Boolean segTitleAsQuestion = docList.get(i).getSegTitleAsQuestion();
                docList.get(i).setId(id);
                docList.get(i).getDocuments().forEach(seg->{
                    seg.setDocId(id);
                    seg.setDocType(docType);
                    seg.setKnowledgeId(knowledgeId);
                    if (segTitleAsQuestion!=null && segTitleAsQuestion){
                        seg.setSegTitleAsQuestion(true);
                    }
                });

                segList.addAll(docList.get(i).getDocuments());
            }
        }

        return storeDocSegService.insertBatchByBo(segList);
    }


    /**
     * 新增知识库文档
     */
    @Override
    @Transactional
    public Boolean insertByBo(StoreDocBo bo) {
        StoreDoc add = MapstructUtils.convert(bo, StoreDoc.class);
        validEntityBeforeSave(add);
        add.setEnabled(EnableStatus.ENABLE.getCode());
        add.setStatus(EnableStatus.ENABLE.getCode());

        // 存储文档
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }

        // 存储文档分段与向量
        bo.getDocuments().forEach(item->{
            item.setDocId(bo.getId());
            item.setDocType(bo.getType());
            item.setKnowledgeId(bo.getKnowledgeId());
            if (bo.getSegTitleAsQuestion()!=null && bo.getSegTitleAsQuestion()){
                item.setSegTitleAsQuestion(true);
            }

        });

        return storeDocSegService.insertBatchByBo(bo.getDocuments());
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

    @Override
    @Transactional
    public Boolean deletByKnowledgeIds(Collection<Long> konwledgeIds) {

        List<Long> docIds = getByKnowledgeIds(konwledgeIds)
                .stream().map(StoreDoc::getId)
                .collect(Collectors.toList());


        return deleteWithValidByIds(docIds,true);
    }

    @Override
    @SneakyThrows
    public void templateExport(HttpServletResponse response) {
        ClassPathResource resource = new ClassPathResource("template/qa_doc_template.md");
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader("Content-disposition", "attachment;filename=" + resource.getFilename() );

        ServletOutputStream outputStream = response.getOutputStream();

        outputStream.write(resource.getInputStream().readAllBytes());

        outputStream.flush();
        outputStream.close();
    }

    @Override
    public List<StoreDocVo> getVoByIds(List<Long> docIds) {
        if (CollectionUtils.isEmpty(docIds)){
            return Collections.emptyList();
        }

        List<StoreDocVo> storeDocVos = baseMapper.selectVoBatchIds(docIds);

        Map<Long, List<StoreDocSegVo>> segNap = storeDocSegService.getVoByDocIds(docIds)
                .stream().collect(Collectors.groupingBy(StoreDocSegVo::getDocId));

        storeDocVos.forEach(doc->{
            doc.setDocuments(segNap.get(doc.getId()));
        });
        return storeDocVos;
    }

    @Override
    public List<StoreDocVo> split(String strategy, SplitDto dto) {


        return null;
    }

    @Override
    @SneakyThrows
    public void export(Long id, HttpServletResponse response) {
        StoreDocVo storeDocVo = queryById(id);
        List<StoreDocSegVo> docSegVos = storeDocSegService.getVoByDocIds(List.of(id));

        String fileName = FileUtil.getPrefix(storeDocVo.getTitle());
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("# "+fileName);
        stringBuilder.append(System.lineSeparator());
        if (StringUtils.isNotEmpty(storeDocVo.getDescr())){
            stringBuilder.append(storeDocVo.getDescr());
            stringBuilder.append(System.lineSeparator());
        }
        for (StoreDocSegVo docSegVo : docSegVos) {
            stringBuilder.append("## "+docSegVo.getTitle());
            stringBuilder.append(System.lineSeparator());
            stringBuilder.append(docSegVo.getContent());
            stringBuilder.append(System.lineSeparator());
        }
        response.setCharacterEncoding("utf-8");
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName+ ".md");

        ServletOutputStream outputStream = response.getOutputStream();

        outputStream.write(stringBuilder.toString().getBytes(StandardCharsets.UTF_8));

        outputStream.flush();
        outputStream.close();
    }


    private List<StoreDoc> getByKnowledgeIds(Collection<Long> konwledgeIds) {
        return baseMapper.selectList(new LambdaQueryWrapper<StoreDoc>()
                .in(StoreDoc::getKnowledgeId,konwledgeIds));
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

        if (CollectionUtils.isEmpty(ids)){
            return true;
        }

        storeDocSegService.deleteByDocId(ids);

        baseMapper.deleteBatchIds(ids);
        return true;
    }


}
