package com.asiainfo.aiagent.knowledge.mapper;

import com.asiainfo.aiagent.knowledge.domain.AppKnowledge;
import com.asiainfo.aiagent.knowledge.domain.vo.AppKnowledgeVo;
import com.asiainfo.aiagent.common.mybatis.core.mapper.BaseMapperPlus;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

/**
 * 应用知识库关联Mapper接口
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
public interface AppKnowledgeMapper extends BaseMapperPlus<AppKnowledge, AppKnowledgeVo> {

    Page<AppKnowledgeVo> getVoPage(@Param("page") Page<Object> page, @Param(Constants.WRAPPER)Wrapper<AppKnowledge> qw);
}
