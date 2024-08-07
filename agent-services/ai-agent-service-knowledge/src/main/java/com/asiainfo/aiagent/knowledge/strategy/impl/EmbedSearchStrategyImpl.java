package com.asiainfo.aiagent.knowledge.strategy.impl;

import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.knowledge.constants.DocMetaData;
import com.asiainfo.aiagent.knowledge.domain.dto.SearchDto;
import com.asiainfo.aiagent.knowledge.enums.SearchMode;
import com.asiainfo.aiagent.knowledge.enums.SplitType;
import com.asiainfo.aiagent.knowledge.strategy.common.DocSearchCommon;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.ai.vectorstore.filter.Filter.ExpressionType.*;
import static org.springframework.ai.vectorstore.filter.Filter.ExpressionType.EQ;

@Service
@RequiredArgsConstructor
public class EmbedSearchStrategyImpl extends DocSearchCommon {

    private final VectorStore vectorStore;

    @Override
    public SearchMode type() {
        return SearchMode.EMBEDDING;
    }


    @Override
    public List<Document> search(SearchDto dto) {
        return vectorStore.similaritySearch(buildSearchRequest(dto));
    }

    private SearchRequest buildSearchRequest(SearchDto dto) {

        List<String> knowledgeIds = dto.getKnowledgeIds().stream().map(String::valueOf).collect(Collectors.toList());


        // 过滤指定知识库id下的所有被启用的文本块
        var exp = new Filter.Expression(
                AND,
                new Filter.Expression(IN, new Filter.Key(DocMetaData.METADATA_KNOWLEDGE_ID), new Filter.Value(knowledgeIds)),
                new Filter.Expression(EQ, new Filter.Key(DocMetaData.METADATA_ENABLE), new Filter.Value(EnableStatus.ENABLE.getCode()))
        );

        return SearchRequest.query(dto.getQueryText())
                .withTopK(dto.getTopN())
                .withSimilarityThreshold(dto.getSimilarity())
                .withFilterExpression(exp);

    }


}
