package com.agents.builder.main.mapper;

import com.agents.builder.common.core.enums.OperateTargetType;
import com.agents.builder.common.mybatis.annotation.DataColumn;
import com.agents.builder.common.mybatis.annotation.DataPermission;
import com.agents.builder.main.domain.Model;
import com.agents.builder.main.domain.vo.ModelVo;
import com.agents.builder.common.mybatis.core.mapper.BaseMapperPlus;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * Mapper接口
 *
 * @author Angus
 * @date 2024-10-31
 */
public interface ModelMapper extends BaseMapperPlus<Model, ModelVo> {

    @Override
    @DataPermission(targetType = OperateTargetType.MODEL, value = {
            @DataColumn(key = "target", value = "id"),
            @DataColumn(key = "userName", value = "create_by")
    })
    default List<ModelVo> selectVoList(Wrapper<Model> wrapper) {
        return BaseMapperPlus.super.selectVoList(wrapper);
    }

    @Override
    @DataPermission(targetType = OperateTargetType.MODEL, value = {
            @DataColumn(key = "target", value = "id"),
            @DataColumn(key = "userName", value = "create_by")
    })
    default <P extends IPage<ModelVo>> P selectVoPage(IPage<Model> page, Wrapper<Model> wrapper) {
        return BaseMapperPlus.super.selectVoPage(page, wrapper);
    }
}
