package com.asiainfo.aiagent.app.mapper;

import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.app.domain.vo.AppVo;
import com.asiainfo.aiagent.common.core.enums.BizTargetType;
import com.asiainfo.aiagent.common.mybatis.annotation.DataColumn;
import com.asiainfo.aiagent.common.mybatis.annotation.DataPermission;
import com.asiainfo.aiagent.common.mybatis.core.mapper.BaseMapperPlus;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 应用Mapper接口
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
public interface AppMapper extends BaseMapperPlus<App, AppVo> {


    @Override
    @DataPermission(targetType = BizTargetType.APP, value = {
            @DataColumn(key = "target", value = "id"),
            @DataColumn(key = "userName", value = "create_by")
    })
    default <P extends IPage<AppVo>> P selectVoPage(IPage<App> page, Wrapper<App> wrapper) {
        return BaseMapperPlus.super.selectVoPage(page, wrapper);
    }
}
