package com.asiainfo.aiagent.knowledge.mapper;

import com.asiainfo.aiagent.knowledge.domain.StoreKnowledge;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreKnowledgeVo;
import com.asiainfo.aiagent.common.mybatis.core.mapper.BaseMapperPlus;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

/**
 * 知识库Mapper接口
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
public interface StoreKnowledgeMapper extends BaseMapperPlus<StoreKnowledge, StoreKnowledgeVo> {

    Page<StoreKnowledgeVo> selectKonwledgeVoPage(@Param("page")Page<StoreKnowledgeVo> page, @Param(Constants.WRAPPER) Wrapper<StoreKnowledge> lqw);
}
