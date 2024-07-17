package com.asiainfo.aiagent.knowledge.mapper;

import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.common.mybatis.core.mapper.BaseMapperPlus;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文档片段Mapper接口
 *
 * @author Yang chao
 * @date 2024-06-25
 */
public interface StoreDocSegMapper extends BaseMapperPlus<StoreDocSeg, StoreDocSegVo> {

    List<StoreDocSegVo> selectVoByWrapper(@Param(Constants.WRAPPER) Wrapper<StoreDocSeg> queryWrapper);
}
