package com.asiainfo.aiagent.app.workflow.node;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson2.JSONObject;
import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.app.workflow.ChainNode;
import com.asiainfo.aiagent.app.workflow.NodeResult;
import com.asiainfo.aiagent.app.workflow.chain.Chain;
import com.asiainfo.aiagent.app.util.EmbedUtil;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.core.utils.SpringUtils;
import com.asiainfo.aiagent.knowledge.constants.DocMetaData;
import com.asiainfo.aiagent.knowledge.domain.BizDocument;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.ai.vectorstore.filter.Filter.ExpressionType.*;

@Slf4j
public class KnowledgeSearchNode extends ChainNode {

    private static VectorStore vectorStore = SpringUtils.getBean(VectorStore.class);

    public KnowledgeSearchNode(String id, String type, String name, Map<String, Object> nodeData, Map<String, Object> context, Map<String, Object> properties, Map<String, Object> config) {
        super(id, type, name, nodeData, context, properties, config);
    }


    @Override
    public NodeResult execute(Chain chain) {
        log.info("workflow==> 开始执行 KnowledgeSearch 节点 data: {}",nodeData);
        long startTime = System.currentTimeMillis();
        List<String> questionReference = (List<String>) nodeData.get("question_reference_address");
        if (CollUtil.isEmpty(questionReference) || questionReference.size()<2){
            log.error("知识库查询节点参数异常");
            throw new ServiceException("知识库查询节点参数异常");
        }
        thisChain = chain;
        String question = (String) getRefField(questionReference).get("question");
        Assert.notEmpty(question,"question is null");

        List<String> knowledgeIds = (List<String>) nodeData.get("dataset_id_list");
        App.KnowledgeStoreSetting knowledgeStoreSetting = ((JSONObject)nodeData.get("dataset_setting")).toJavaObject(App.KnowledgeStoreSetting.class);

        List<Document> documents = vectorStore.similaritySearch(buildQueryRequest(question, knowledgeIds, knowledgeStoreSetting));

        List<BizDocument> bizDocuments = DocUtil.toBizDocuments(documents);

        String documentText = DocUtil.toBizDocuments(documents)
                .stream().map(BizDocument::getContent)
                .collect(Collectors.joining(System.lineSeparator()));

        return new NodeResult(Map.of("paragraph_list",bizDocuments,
                "question", question,
                "data",documentText,
                "start_time", startTime),Map.of(),null);
    }

    @Override
    public void validate(Chain chain) {

    }


    private SearchRequest buildQueryRequest(String question,List<String> knowledgeIds, App.KnowledgeStoreSetting knowledgeStoreSetting) {
        Filter.Expression exp = buildExpression(knowledgeIds);

        return SearchRequest.query(question)
                .withTopK(knowledgeStoreSetting.getTopN())
                .withSimilarityThreshold(knowledgeStoreSetting.getSimilarity())
                .withFilterExpression(exp);
    }

    private Filter.Expression buildExpression(List<String> knowledgeIds) {
        return new Filter.Expression(
                AND,
                new Filter.Expression(IN, new Filter.Key(DocMetaData.METADATA_KNOWLEDGE_ID), new Filter.Value(knowledgeIds)),
                new Filter.Expression(EQ, new Filter.Key(DocMetaData.METADATA_ENABLE), new Filter.Value(EnableStatus.ENABLE.getCode()))
        );
    }


    @Override
    public Map<String, Object> getDetails(Integer index) {
        HashMap<String, Object> map = new HashMap<>() {
            {
                put("question", context.get("question"));
                put("paragraph_list",context.get("paragraph_list"));
                put("index", index);
            }
        };
        map.putAll(commonDetails());
        return map;

    }
}
