package com.asiainfo.aiagent.app.mapper;

import com.asiainfo.aiagent.app.domain.ChatRecords;
import com.asiainfo.aiagent.app.domain.vo.ChatRecordsVo;
import com.asiainfo.aiagent.common.mybatis.core.mapper.BaseMapperPlus;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

/**
 * 对话记录Mapper接口
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
public interface ChatRecordsMapper extends BaseMapperPlus<ChatRecords, ChatRecordsVo> {

    Page<ChatRecordsVo> getVoPage(@Param("page") Page<ChatRecords> page,@Param(Constants.WRAPPER) Wrapper<ChatRecords> qw);
}
