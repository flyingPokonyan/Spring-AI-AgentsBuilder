package com.asiainfo.aiagent.app.service.impl;

import com.asiainfo.aiagent.app.domain.AppKnowledge;
import com.asiainfo.aiagent.app.domain.vo.ChatSessionVo;
import com.asiainfo.aiagent.app.mapper.AppKnowledgeMapper;
import com.asiainfo.aiagent.app.service.IAppKnowledgeService;
import com.asiainfo.aiagent.app.service.IChatSessionService;
import com.asiainfo.aiagent.app.service.IQuestionCategoryService;
import com.asiainfo.aiagent.common.core.utils.MapstructUtils;
import com.asiainfo.aiagent.common.core.utils.StringUtils;
import com.asiainfo.aiagent.common.mybatis.core.page.TableDataInfo;
import com.asiainfo.aiagent.common.mybatis.core.page.PageQuery;
import com.asiainfo.aiagent.knowledge.domain.dto.SearchDto;
import com.asiainfo.aiagent.knowledge.domain.vo.SearchVo;
import com.asiainfo.aiagent.knowledge.service.IStoreKnowledgeService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.asiainfo.aiagent.app.domain.bo.AppBo;
import com.asiainfo.aiagent.app.domain.vo.AppVo;
import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.app.mapper.AppMapper;
import com.asiainfo.aiagent.app.service.IAppService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 应用Service业务层处理
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@RequiredArgsConstructor
@Service
public class AppServiceImpl implements IAppService {

    private final AppMapper baseMapper;

    private final IAppKnowledgeService appKnowledgeService;

    private final IQuestionCategoryService questionCategoryService;

    private final IStoreKnowledgeService storeKnowledgeService;

    private final IChatSessionService chatSessionService;

    /**
     * 查询应用
     */
    @Override
    public AppVo queryById(Long id){
        AppVo appVo = baseMapper.selectVoById(id);

        appVo.setKnowledgeIds(appKnowledgeService.getByAppIds(List.of(appVo.getId()))
                .stream().map(AppKnowledge::getKnowledgeId).collect(Collectors.toList()));

        appVo.setQuestionCategories(questionCategoryService.getByAppIds(List.of(appVo.getId())));

        return appVo;
    }

    /**
     * 查询应用列表
     */
    @Override
    public TableDataInfo<AppVo> queryPageList(AppBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<App> lqw = buildQueryWrapper(bo);
        Page<AppVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询应用列表
     */
    @Override
    public List<AppVo> queryList(AppBo bo) {
        LambdaQueryWrapper<App> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<App> buildQueryWrapper(AppBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<App> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), App::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getDescr()), App::getDescr, bo.getDescr());
        lqw.eq(StringUtils.isNotBlank(bo.getLogo()), App::getLogo, bo.getLogo());
        lqw.eq(bo.getMultipleWheels() != null, App::getMultipleWheels, bo.getMultipleWheels());
        lqw.eq(StringUtils.isNotBlank(bo.getPrologue()), App::getPrologue, bo.getPrologue());
        return lqw;
    }

    /**
     * 新增应用
     */
    @Override
    @Transactional
    public Boolean insertByBo(AppBo bo) {
        App add = MapstructUtils.convert(bo, App.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        // 添加知识库关联
        List<AppKnowledge> appKnowledgeList = bo.getKnowledgeIds().stream().map(id -> {
            AppKnowledge appKnowledge = new AppKnowledge();
            appKnowledge.setAppId(add.getId());
            appKnowledge.setKnowledgeId(id);
            return appKnowledge;
        }).collect(Collectors.toList());
        appKnowledgeService.saveBatch(appKnowledgeList);
        // 添加问题分类

        bo.getQuestionCategories().forEach(item->{
            item.setAppId(add.getId());
        });
        questionCategoryService.insertBatchByBo(bo.getQuestionCategories());
        return flag;
    }

    /**
     * 修改应用
     */
    @Override
    @Transactional
    public Boolean updateByBo(AppBo bo) {
        App update = MapstructUtils.convert(bo, App.class);
        validEntityBeforeSave(update);

        // 删除知识库关联
        appKnowledgeService.deleteByAppIds(List.of(update.getId()));

        // 添加新知识库关联
        if (!CollectionUtils.isEmpty(bo.getKnowledgeIds())){
            List<AppKnowledge> appKnowledgeList = bo.getKnowledgeIds().stream().map(id -> {
                AppKnowledge appKnowledge = new AppKnowledge();
                appKnowledge.setAppId(update.getId());
                appKnowledge.setKnowledgeId(id);
                return appKnowledge;
            }).collect(Collectors.toList());

            appKnowledgeService.saveBatch(appKnowledgeList);
        }

        // 删除问题分类
        questionCategoryService.deleteByAppIds(List.of(update.getId()));

        // 更新问题分类
        if (!CollectionUtils.isEmpty(bo.getQuestionCategories())){
            bo.getQuestionCategories().forEach(item->{
                item.setAppId(update.getId());
            });
            questionCategoryService.insertBatchByBo(bo.getQuestionCategories());
        }

        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(App entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除应用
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
        // 删除问题类型
        questionCategoryService.deleteByAppIds(ids);
        //  删除知识库关联
        appKnowledgeService.deleteByAppIds(ids);

        //  删除会话 （删除问答记录）
        chatSessionService.deleteByAppIds(ids);

        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<SearchVo> hitTest(SearchDto dto) {
        List<Long> knowledgeIds = appKnowledgeService.getByAppIds(List.of(dto.getAppId())).stream().map(AppKnowledge::getKnowledgeId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(knowledgeIds)){
            return Collections.emptyList();
        }
        dto.setKnowledgeIds(knowledgeIds);
        return storeKnowledgeService.search(dto);
    }

    @Override
    public App getBySessionId(Long sessionId) {
        ChatSessionVo sessionVo = chatSessionService.queryById(sessionId);
        if (sessionVo == null)return null;
        return baseMapper.selectById(sessionVo.getAppId());
    }

    @Override
    public App getById(Long appId) {
        return baseMapper.selectById(appId);
    }
}
