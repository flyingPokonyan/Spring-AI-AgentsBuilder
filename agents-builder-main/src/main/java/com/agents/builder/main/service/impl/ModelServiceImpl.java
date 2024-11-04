package com.agents.builder.main.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.agents.builder.common.core.enums.StrStatus;
import com.agents.builder.common.core.utils.MapstructUtils;
import com.agents.builder.common.core.utils.StringUtils;
import com.agents.builder.common.mybatis.core.page.TableDataInfo;
import com.agents.builder.common.mybatis.core.page.PageQuery;
import com.agents.builder.main.domain.vo.ModelFormVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.agents.builder.main.domain.bo.ModelBo;
import com.agents.builder.main.domain.vo.ModelVo;
import com.agents.builder.main.domain.Model;
import com.agents.builder.main.mapper.ModelMapper;
import com.agents.builder.main.service.IModelService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * Service业务层处理
 *
 * @author Angus
 * @date 2024-10-31
 */
@RequiredArgsConstructor
@Service
public class ModelServiceImpl implements IModelService {

    private final ModelMapper baseMapper;

    /**
     * 查询
     */
    @Override
    public ModelVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询列表
     */
    @Override
    public TableDataInfo<ModelVo> queryPageList(ModelBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Model> lqw = buildQueryWrapper(bo);
        Page<ModelVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询列表
     */
    @Override
    public List<ModelVo> queryList(ModelBo bo) {
        LambdaQueryWrapper<Model> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Model> buildQueryWrapper(ModelBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<Model> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getName()), Model::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getModelType()), Model::getModelType, bo.getModelType());
        lqw.like(StringUtils.isNotBlank(bo.getModelName()), Model::getModelName, bo.getModelName());
        lqw.eq(StringUtils.isNotBlank(bo.getProvider()), Model::getProvider, bo.getProvider());
        lqw.eq(StringUtils.isNotBlank(bo.getMeta()), Model::getMeta, bo.getMeta());
        lqw.eq(bo.getStatus()!=null, Model::getStatus, bo.getStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getPermissionType()), Model::getPermissionType, bo.getPermissionType());
        return lqw;
    }

    /**
     * 新增
     */
    @Override
    public Boolean insertByBo(ModelBo bo) {
        Model add = MapstructUtils.convert(bo, Model.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setCreateTime(add.getCreateTime());
        }
        return flag;
    }

    /**
     * 修改
     */
    @Override
    public Boolean updateByBo(ModelBo bo) {
        Model update = MapstructUtils.convert(bo, Model.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Model entity){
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
    public List<ModelFormVo> getModelForms(ModelBo bo) {
        ModelFormVo formVo1 = ModelFormVo.builder()
                .inputType("TextInput")
                .label("API 域名")
                .required(true)
                .triggerType("OPTION_LIST")
                .field("api_base")
                .build();
        ModelFormVo formVo2 = BeanUtil.copyProperties(formVo1, ModelFormVo.class);

        formVo2.setField("api_key");
        formVo2.setInputType("PasswordInput");
        formVo2.setLabel("API KEY");
        return List.of(formVo1, formVo2);
    }

    @Override
    public List<ModelVo> getActivedByIdAndType(List<Long> modelIdList, String type) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<Model>()
                .in(Model::getId, modelIdList)
                .eq(StringUtils.isNotBlank(type),Model::getModelType, type)
                .eq(Model::getStatus, StrStatus.SUCCESS.getKey()));
    }
}
