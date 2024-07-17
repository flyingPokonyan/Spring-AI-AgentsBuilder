package com.asiainfo.aiagent.knowledge.strategy;

import com.asiainfo.aiagent.knowledge.domain.dto.SearchDto;
import com.asiainfo.aiagent.knowledge.enums.SearchMode;
import org.springframework.ai.document.Document;

import java.util.List;

public interface DocSearchStrategy {

    SearchMode type();

    List<Document> search(SearchDto dto);
}
