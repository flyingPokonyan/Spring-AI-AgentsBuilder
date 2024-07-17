package com.asiainfo.aiagent.knowledge.strategy;

import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocVo;
import com.asiainfo.aiagent.knowledge.enums.SplitType;

import java.io.File;
import java.util.List;

/**
 * doc split service
 *
 * @author Angus
 * @date 2024/06/26
 */
public interface DocSplitStrategy {

    List<StoreDocVo> split(SplitDto dto);

    SplitType type();




}
