package com.asiainfo.aiagent.knowledge.mapper;

import com.asiainfo.aiagent.knowledge.domain.StoreDoc;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.common.mybatis.core.mapper.BaseMapperPlus;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

/**
 * 知识库文档Mapper接口
 *
 * @author Yang chao
 * @date 2024-06-25
 */
public interface StoreDocMapper extends BaseMapperPlus<StoreDoc, StoreDocVo> {

    Page<StoreDocVo> selectDocVoPage(@Param("page") Page<StoreDocVo> page, @Param(Constants.WRAPPER)Wrapper<StoreDoc> lqw);
}
