package com.asiainfo.aiagent.knowledge.mapper;

import com.asiainfo.aiagent.knowledge.domain.StoreQuestion;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreQuestionVo;
import com.asiainfo.aiagent.common.mybatis.core.mapper.BaseMapperPlus;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

/**
 * 问题Mapper接口
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
public interface StoreQuestionMapper extends BaseMapperPlus<StoreQuestion, StoreQuestionVo> {

    Page<StoreQuestionVo> getVoPage(@Param("page") Page<StoreQuestion> page,@Param(Constants.WRAPPER) Wrapper<StoreQuestion> qw);
}
