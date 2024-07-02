package com.asiainfo.aiagent.app.service.impl;


import com.alibaba.excel.EasyExcel;
import com.asiainfo.aiagent.app.constants.AlarmConts;

import com.asiainfo.aiagent.app.domain.dto.ChatMessageDto;
import com.asiainfo.aiagent.app.domain.dto.AlarmKeywords;
import com.asiainfo.aiagent.app.domain.vo.ChatMessageVo;
import com.asiainfo.aiagent.app.service.ChatService;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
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
import reactor.core.publisher.Flux;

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

    private final StreamingChatLanguageModel streamChatModel;


    private static List<AlarmKeywords> keywordsList = new ArrayList<>();

    @Value("${ai.agent.maxResults}")
    private Integer maxResults;

    @Value("${ai.agent.minScore}")
    private Double minScore;

    private static String promptDefault = "你是一个专业的网络工程师，你精通思科和华为网络设备的各种告警信息。\n" +
            "现在你需要按照以下给出的文档和要求回答问题\n" +
            "要求：\n" +
            "1、描述告警发生的时间、发生告警的设备类型及ip、告警类型、以及具体的告警描述详情信息\n" +
            "2、列出发生此告警所有的可能情况\n" +
            "3、给出此告警的处理建议和方法\n" +
            "4、请保证答案与已知信息中的格式与信息一致。\n" +
            "5、请使用中文来回答。\n" +
            "文档：\n" +
            "{{data}}\n" +
            "问题：\n" +
            "{{question}}\n";

//    private static  String promptDefault = "已知信息：\n" +
//            "{{data}}\n" +
//            "回答要求：\n" +
//            "- 如果已知信息中没有相关知识，请回答并且只能是“没有在知识库中查找到相关信息，建议咨询相关技术支持”。\n" +
//            "- 请不要过度推理，尽量使用已知信息的原文来回答用户的问题。\n" +
//            "- 请保证答案与已知信息中的格式与信息一致。\n" +
//
//            "- 已知信息中的图片、链接地址和脚本语言请直接返回。\n" +
//            "- 请使用中文来回答。\n" +
//            "问题：\n" +
//            "{{question}} \n";

    private static final String add = "问题中告警类型是：%s，你回答时需要将告警类型替换为'%s'";

    @PostConstruct
    public void init() {
        String fileName = "D:\\文档\\ainms\\alarm-keywords.xlsx";
        keywordsList = EasyExcel.read(fileName).head(AlarmKeywords.class).sheet().doReadSync();
    }

    @Override
    public Flux<ChatMessageVo> streamChat(ChatMessageDto dto) {

//        double similarity = Similarity.phraseSimilarity(AlarmConts.ALARM_DEMO, dto.getQuestion());

        List<Double> embed1 = embeddingModel.embed(AlarmConts.ALARM_DEMO).content().vectorAsList().stream()
                .map(Float::doubleValue).collect(Collectors.toList());


        List<Double> embed2 = embeddingModel.embed(dto.getQuestion()).content().vectorAsList().stream()
                .map(Float::doubleValue).collect(Collectors.toList());

        double similarity = SimpleVectorStore.EmbeddingMath.cosineSimilarity(embed1,embed2);

        if (similarity>0.5){
            AlarmKeywords keywords = matchKeys(dto.getQuestion());
            String format = String.format(add, keywords.getType(), keywords.getType());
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


        PromptTemplate promptTemplate = PromptTemplate.from(promptDefault);

        Map<String, Object> variables = new HashMap<>();
        variables.put("question", dto.getQuestion());
        variables.put("data", !StringUtils.hasText(information)?"没有相关知识":information);

        Prompt prompt = promptTemplate.apply(variables);
        log.info("提示词：{}",prompt.toUserMessage().text());

        Boolean complete = false;



//        streamChatModel.generate(prompt.toUserMessage(), new StreamingResponseHandler<AiMessage>(){
//            @Override
//            public void onNext(String s) {
//                return flux.doOnNext();
//            }
//
//            @Override
//            public void onComplete(Response<AiMessage> response) {
//                return complete = true;
//            }
//
//            @Override
//            public void onError(Throwable throwable) {
//                throwable.printStackTrace();
//            }
//        });

        AiMessage content = chatLanguageModel.generate(prompt.toUserMessage()).content();
        String answer = content.text();
//        if(answer.contains("没有在知识库")){
//            return Flux.just("没有在知识库中查找到相关信息，我是一个告警助手只负责回答告警相关问题");
//        }

        return Flux.just(answer).map(s->{
           return ChatMessageVo.builder()
                    .content(s.replace("\n\n","\n")).build();
        });
//        return content.text();
    }

    @Override
    public Flux<ChatMessageVo> simpleStreamChat(ChatMessageDto dto) {
        return null;
    }

    @Override
    public Flux<ChatMessageVo> streamChat1(ChatMessageDto dto) {
        return null;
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
