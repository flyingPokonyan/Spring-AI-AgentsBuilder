package com.asiainfo.aiagent.main.service.impl;


import com.alibaba.excel.EasyExcel;
import com.asiainfo.aiagent.main.constants.AlarmConts;
import com.asiainfo.aiagent.main.es.mapper.ESAlarmKeyRepository;
import com.asiainfo.aiagent.main.common.ConditionDTO;
import com.asiainfo.aiagent.main.es.domain.AlarmKeywords;
import com.asiainfo.aiagent.main.service.ChatService;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.xm.Similarity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.joining;

@Service("v1ChatService")
@RequiredArgsConstructor
@Slf4j
public class V1ChatServiceImpl implements ChatService {

    private final EmbeddingModel embeddingModel;

    private final EmbeddingStore embeddingStore;

    private final ChatLanguageModel chatLanguageModel;

    private final ESAlarmKeyRepository esAlarmKeyRepository;

    private static List<AlarmKeywords> keywordsList = new ArrayList<>();

    @Value("${ai.agent.maxResults}")
    private Integer maxResults;

    @Value("${ai.agent.minScore}")
    private Double minScore;

    private static  String promptDefault = "已知信息：\n" +
            "{{data}}\n" +
            "回答要求：\n" +
            "- 如果已知信息中没有相关知识，请回答并且只能是“没有在知识库中查找到相关信息，建议咨询相关技术支持”。\n" +
            "- 请不要过度推理，尽量使用已知信息的原文来回答用户的问题。\n" +
            "- 请保证答案与已知信息中描述的一致。\n" +
            "- 请使用 Markdown 语法优化答案的格式。\n" +
            "- 已知信息中的图片、链接地址和脚本语言请直接返回。\n" +
            "- 请使用中文来回答。\n" +
            "问题：\n" +
            "{{question}} \n";

    private static final String add = "问题中告警的名称是：%s,你回答时需要带上这个名称";

    @PostConstruct
    public void init() {
        String fileName = "D:\\文档\\ainms\\alarm-keywords.xlsx";
        keywordsList = EasyExcel.read(fileName).head(AlarmKeywords.class).sheet().doReadSync();
    }

    @Override
    public String chat(ConditionDTO dto) {

//        double similarity = Similarity.phraseSimilarity(AlarmConts.ALARM_DEMO, dto.getQuestion());

        List<Double> embed1 = embeddingModel.embed(AlarmConts.ALARM_DEMO).content().vectorAsList().stream()
                .map(Float::doubleValue).collect(Collectors.toList());


        List<Double> embed2 = embeddingModel.embed(dto.getQuestion()).content().vectorAsList().stream()
                .map(Float::doubleValue).collect(Collectors.toList());

        double similarity = SimpleVectorStore.EmbeddingMath.cosineSimilarity(embed1,embed2);

        if (similarity>0.6){
            AlarmKeywords keywords = matchKeys(dto.getQuestion());
            String format = String.format(add, keywords.getType());
            log.info("拼接提示词：{}===============》",format);
            promptDefault = promptDefault +format;
        }

        log.info("question: {}",dto.getQuestion());
        Embedding questionEmbedding = embeddingModel.embed(dto.getQuestion()).content();

        EmbeddingSearchRequest searchRequest = new EmbeddingSearchRequest(questionEmbedding, maxResults, minScore, null);

        List<EmbeddingMatch> matchList = embeddingStore.search(searchRequest).matches();

        String information = matchList.stream()
                .map(match -> {
                    TextSegment embedded = (TextSegment) match.embedded();
                    return embedded.text();
                })
                .collect(joining("\n\n"));


        PromptTemplate promptTemplate = PromptTemplate.from(StringUtils.hasText(dto.getPromptTemplate())?dto.getPromptTemplate():promptDefault);

        Map<String, Object> variables = new HashMap<>();
        variables.put("question", dto.getQuestion());
        variables.put("data", !StringUtils.hasText(information)?"没有相关知识":information);

        Prompt prompt = promptTemplate.apply(variables);
        log.info("提示词：{}",prompt.toUserMessage().text());
        AiMessage content = chatLanguageModel.generate(prompt.toUserMessage()).content();
        String answer = content.text();
        if(answer.contains("没有在知识库")){
            return "没有在知识库中查找到相关信息，我是一个告警助手只负责回答告警相关问题";

        }

        return content.text();
    }

    private AlarmKeywords matchKeys(String question) {
        long start = System.currentTimeMillis();

        List<AlarmKeywords> similarKeys = new ArrayList<>();

        for (AlarmKeywords item : keywordsList) {
            String keywords = item.getKeywords();
            if (question.matches(keywords)){
                log.info("匹配到关键字：{} ",keywords);

                similarKeys.add(item);
            }
        }

        log.info("耗时：{} ",System.currentTimeMillis()-start);
        return similarKeys.get(0);
    }
}
