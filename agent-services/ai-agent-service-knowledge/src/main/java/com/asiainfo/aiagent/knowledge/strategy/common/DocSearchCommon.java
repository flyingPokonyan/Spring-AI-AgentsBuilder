package com.asiainfo.aiagent.knowledge.strategy.common;

import com.asiainfo.aiagent.knowledge.domain.dto.SearchDto;
import com.asiainfo.aiagent.knowledge.strategy.DocSearchStrategy;
import org.springframework.ai.document.Document;

import java.util.List;

public abstract class DocSearchCommon implements DocSearchStrategy {


    @Override
    public List<Document> search(SearchDto dto) {
        // 召回文档
        return null;
    }
}
