package com.agents.builder.main.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.agents.builder.common.core.utils.MapstructUtils;
import com.agents.builder.common.core.utils.StringUtils;
import com.agents.builder.common.mybatis.core.page.TableDataInfo;
import com.agents.builder.common.mybatis.core.page.PageQuery;
import com.agents.builder.main.domain.bo.ParagraphBo;
import com.agents.builder.main.domain.bo.ProblemBo;
import com.agents.builder.main.domain.dto.DocImproveDto;
import com.agents.builder.main.service.IParagraphService;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.agents.builder.main.domain.bo.ApplicationChatRecordBo;
import com.agents.builder.main.domain.vo.ApplicationChatRecordVo;
import com.agents.builder.main.domain.ApplicationChatRecord;
import com.agents.builder.main.mapper.ApplicationChatRecordMapper;
import com.agents.builder.main.service.IApplicationChatRecordService;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Service业务层处理
 *
 * @author Angus
 * @date 2024-10-31
 */
@RequiredArgsConstructor
@Service
public class ApplicationChatRecordServiceImpl implements IApplicationChatRecordService {

    private final ApplicationChatRecordMapper baseMapper;

    private final IParagraphService paragraphService;

    /**
     * 查询
     */
    @Override
    public ApplicationChatRecordVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询列表
     */
    @Override
    public TableDataInfo<ApplicationChatRecordVo> queryPageList(ApplicationChatRecordBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ApplicationChatRecord> lqw = buildQueryWrapper(bo);
        Page<ApplicationChatRecordVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询列表
     */
    @Override
    public List<ApplicationChatRecordVo> queryList(ApplicationChatRecordBo bo) {
        LambdaQueryWrapper<ApplicationChatRecord> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ApplicationChatRecord> buildQueryWrapper(ApplicationChatRecordBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ApplicationChatRecord> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getVoteStatus()!=null, ApplicationChatRecord::getVoteStatus, bo.getVoteStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getProblemText()), ApplicationChatRecord::getProblemText, bo.getProblemText());
        lqw.eq(StringUtils.isNotBlank(bo.getAnswerText()), ApplicationChatRecord::getAnswerText, bo.getAnswerText());
        lqw.eq(bo.getMessageTokens() != null, ApplicationChatRecord::getMessageTokens, bo.getMessageTokens());
        lqw.eq(bo.getAnswerTokens() != null, ApplicationChatRecord::getAnswerTokens, bo.getAnswerTokens());
        lqw.eq(bo.getRunTime() != null, ApplicationChatRecord::getRunTime, bo.getRunTime());
        lqw.eq(bo.getChatId() != null, ApplicationChatRecord::getChatId, bo.getChatId());
        return lqw;
    }

    /**
     * 新增
     */
    @Override
    public Boolean insertByBo(ApplicationChatRecordBo bo) {
        ApplicationChatRecord add = MapstructUtils.convert(bo, ApplicationChatRecord.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改
     */
    @Override
    public Boolean updateByBo(ApplicationChatRecordBo bo) {
        ApplicationChatRecord update = MapstructUtils.convert(bo, ApplicationChatRecord.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ApplicationChatRecord entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    @Transactional
    public Boolean deleteByChatId(Collection<Long> chatIds) {
        List<ApplicationChatRecord> chatRecordList = getByChatId(chatIds);
        if (CollUtil.isEmpty(chatRecordList)){
            return true;
        }
        return deleteWithValidByIds(chatRecordList.stream().map(ApplicationChatRecord::getId).collect(Collectors.toList()), true);
    }

    @Override
    public Boolean insert(ApplicationChatRecord chatRecords) {
        return baseMapper.insert(chatRecords) > 0;
    }

    @Override
    public List<ApplicationChatRecord> getLastByChatId(Long chatId, int lastN) {
        return baseMapper.selectList(new LambdaQueryWrapper<ApplicationChatRecord>()
                .eq(ApplicationChatRecord::getChatId,chatId)
                .orderByDesc(ApplicationChatRecord::getCreateTime)
                .last("limit " + lastN));
    }

    @Override
    @Transactional
    public ApplicationChatRecordVo improveDoc(DocImproveDto dto) {
        long paragraphId = IdWorker.getId();

        // 添加段落与问题
        ParagraphBo paragraphBo = new ParagraphBo();
        paragraphBo.setId(paragraphId);
        paragraphBo.setDocumentId(dto.getDocumentId());
        paragraphBo.setContent(dto.getContent());
        paragraphBo.setTitle(dto.getTitle());
        paragraphBo.setDatasetId(dto.getDatasetId());
        paragraphBo.setProblemList(List.of(ProblemBo.builder().content(dto.getProblemText()).build()));
        paragraphService.insertByBo(paragraphBo);

        // 更新分段关联
        ApplicationChatRecord chatRecord = new ApplicationChatRecord();
        chatRecord.setId(dto.getRecordId());
        chatRecord.setImproveParagraphIdList(List.of(paragraphId));
        baseMapper.updateById(chatRecord);

        return queryById(dto.getRecordId());
    }

    private List<ApplicationChatRecord> getByChatId(Collection<Long> chatIds) {
        if (CollUtil.isEmpty(chatIds)){
            return Collections.emptyList();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<ApplicationChatRecord>()
                .in(ApplicationChatRecord::getChatId, chatIds));
    }
}
