package com.asiainfo.aiagent.app.mapper;

import com.asiainfo.aiagent.app.domain.ChatSession;
import com.asiainfo.aiagent.app.domain.vo.ChatSessionVo;
import com.asiainfo.aiagent.common.mybatis.core.mapper.BaseMapperPlus;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

/**
 * 会话Mapper接口
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
public interface ChatSessionMapper extends BaseMapperPlus<ChatSession, ChatSessionVo> {

    Page<ChatSessionVo> getVoPage(@Param("page") Page<ChatSession> page,@Param(Constants.WRAPPER) Wrapper<ChatSession> qw);
}
