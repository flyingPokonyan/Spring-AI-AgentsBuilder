package com.asiainfo.aiagent.knowledge.strategy;

import com.asiainfo.aiagent.common.core.enums.DocType;
import com.asiainfo.aiagent.knowledge.domain.dto.SplitDto;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * doc split service
 *
 * @author Angus
 * @date 2024/06/26
 */
public interface DocSplitStrategy {

    List<StoreDocSegVo> split(SplitDto dto, MultipartFile file);

    DocType type();


}
