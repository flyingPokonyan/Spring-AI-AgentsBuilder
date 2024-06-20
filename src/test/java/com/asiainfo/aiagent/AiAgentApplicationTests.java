package com.asiainfo.aiagent;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import com.alibaba.excel.EasyExcel;
import com.asiainfo.aiagent.es.domain.AlarmKeywords;
import com.asiainfo.aiagent.es.mapper.ESAlarmKeyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.BaseQuery;
import org.springframework.data.elasticsearch.core.query.Query;

import java.util.List;

@SpringBootTest
class AiAgentApplicationTests {

    @Autowired
    ESAlarmKeyRepository esAlarmKeyRepository;

    @Autowired
    ElasticsearchTemplate elasticsearchTemplate;

    @Autowired
    private  ZhiPuAiChatModel chatModel;

    @Autowired
    private  ZhiPuAiEmbeddingModel embeddingModel;

    @Test
    void contextLoads() {
//        String fileName = "D:\\文档\\ainms\\alarm-keywords.xlsx";
//        List<AlarmKeywords> list = EasyExcel.read(fileName).head(AlarmKeywords.class).sheet().doReadSync();
//        System.out.println(list);
//        esAlarmKeyRepository.saveAll(list);
//        List<AlarmKeywords> keywords = esAlarmKeyRepository.getByKeywords("Jun 5 10:56:26 219.158.1.221 171571537: RP/2/RP0/CPU0:Jun 5 10:55:23.165 : invmgr[261]: %ROUTING-ISIS-4-ADJCHANGE Up : Node: 2/6/CPU0, state: BRINGDOWN");

        AlarmKeywords keywords = new AlarmKeywords();
        keywords.setKeywords("Jun 5 10:56:26 219.158.1.221 171571537: RP/2/RP0/CPU0:Jun 5 10:55:23.165 : invmgr[261]: %ROUTING-ISIS-4-ADJCHANGE Up : Node: 2/6/CPU0, state: BRINGDOWN");

//        Page<AlarmKeywords> page = esAlarmKeyRepository.searchSimilar(keywords, new String[]{"keywords"}, Pageable.ofSize(3));


        SearchHits<AlarmKeywords> search = elasticsearchTemplate.search(buildQuery(keywords.getKeywords()).build(), AlarmKeywords.class, IndexCoordinates.of("alarm-keywords"));

        System.out.println(search.getSearchHits());
    }

    private NativeQueryBuilder buildQuery(String keywords) {
        // 条件构造器
        NativeQueryBuilder nativeSearchQueryBuilder = new NativeQueryBuilder();
        BoolQuery.Builder bool = QueryBuilders.bool();
        // 根据关键词搜索文章标题或内容
        bool.must(QueryBuilders.match(m->m.analyzer("ik_max_word")
                .field("keywords")
                .query(keywords)));

        nativeSearchQueryBuilder.withQuery(bool.build()._toQuery());
        return nativeSearchQueryBuilder;
    }

    @Test
    void test() {

        System.out.println(embeddingModel.embed("这条告警什么意思？"));
        System.out.println("=============================");
        System.out.println(embeddingModel.embed("IPRT-3-ROUTELIMITEXCEEDED exceeded ,这条告警是什么意思？"));


    }

}
