package com.asiainfo.aiagent.knowledge.mapper;

import com.asiainfo.aiagent.knowledge.domain.StoreSegQuestion;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreSegQuestionVo;
import com.asiainfo.aiagent.common.mybatis.core.mapper.BaseMapperPlus;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

/**
 * 分段问题关联Mapper接口
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
public interface StoreSegQuestionMapper extends BaseMapperPlus<StoreSegQuestion, StoreSegQuestionVo> {

    Page<StoreSegQuestionVo> getVoPage(@Param("page") Page<StoreSegQuestion> page, @Param(Constants.WRAPPER) Wrapper<StoreSegQuestion> qw);
}
