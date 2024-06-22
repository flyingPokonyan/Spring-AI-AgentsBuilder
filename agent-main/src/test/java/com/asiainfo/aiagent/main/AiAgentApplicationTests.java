package com.asiainfo.aiagent.main;

import cn.hutool.core.io.FileUtil;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import com.alibaba.excel.EasyExcel;
import com.asiainfo.aiagent.main.es.domain.AlarmKeywords;
import com.asiainfo.aiagent.main.es.mapper.ESAlarmKeyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@SpringBootTest
class AiAgentApplicationTests {

    @Autowired
    ESAlarmKeyRepository esAlarmKeyRepository;

    @Autowired
    ElasticsearchTemplate elasticsearchTemplate;


    @org.junit.jupiter.api.Test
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

    @org.junit.jupiter.api.Test
    void test() {


        String fileName = "D:\\文档\\ainms\\alarm-keywords.xlsx";
        List<AlarmKeywords> list = EasyExcel.read(fileName).head(AlarmKeywords.class).sheet().doReadSync();

        Map<String, AtomicInteger> map = list.stream().collect(Collectors.toMap(k -> k.getKeywords(), v -> {
            return new AtomicInteger(0);
        }, (i1, i2) -> i1));


        List<String> lines1 = FileUtil.readLines("F:\\ainx\\data\\syslog.20240610", Charset.defaultCharset());

        lines1.forEach(line->{
            list.forEach(item->{
                String reg = item.getKeywords();

            });

        });


        List<String> lines2 = FileUtil.readLines("F:\\ainx\\data\\syslog.20240608", Charset.defaultCharset());


    }

}
