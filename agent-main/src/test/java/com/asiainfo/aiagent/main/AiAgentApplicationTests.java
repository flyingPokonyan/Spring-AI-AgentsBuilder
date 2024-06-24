package com.asiainfo.aiagent.main;

import cn.hutool.core.io.FileUtil;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import com.alibaba.excel.EasyExcel;
import com.asiainfo.aiagent.main.es.domain.AlarmKeywords;
import com.asiainfo.aiagent.main.es.mapper.ESAlarmKeyRepository;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.xm.Similarity;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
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

    @Autowired
    private OllamaEmbeddingModel embeddingModel;

    @Autowired
    private  ChatLanguageModel chatLanguageModel;

    @Test
    void testChat() {
        String prompt = "你是一个专业的网络工程师，你精通思科和华为网络设备的各种告警信息。\n" +
                "现在你需要按照如下要求回答以下问题:\n" +
                "1、描述告警发生的时间、发生告警的设备类型及ip、告警类型、以及具体的告警描述详情信息\n" +
                "2、列出发生此告警所有的可能情况\n" +
                "3、给出此告警的处理建议和方法\n" +
                "问题：\n";


        String generate = chatLanguageModel.generate(prompt + "Mar  8 14:56:17 218.158.1.60 LC/0/0/CPU0:Mar  8 06:55:49.834 : ifmgr[211]: %PKT_INFRA-LINK-3-UPDOWN : Interface GigabitEthernet0/0/0/2, changed state to Down ，这条告警什么意思？");

        System.out.println(generate);
    }


//    @Test
    void testSimilarity() {
        String s1 = "Jun 11 17:49:15 219.158.1.47 1080482: RP/0/RP1/CPU0:Jun 11 17:48:09.953 : bgp[1053]: %ROUTING-BGP-5-ADJCHANGE_DETAIL : neighbor 142.250.172.0 Down - BGP Notification received, administrative shutdown (VRF: default; AFI/SAFI: 1/1) (AS: 15169) , 这条告警什么意思？";

        String s2 = "这条告警要怎么处理？Jun 5 10:56:26 219.158.1.221 171571537: RP/2/RP0/CPU0:Jun 5 10:55:23.165 : invmgr[261]: %PLATFORM-INV-6-NODE_STATE_CHANGE : Node: 2/6/CPU0, state: BRINGDOWN";

        List<Double> embed1 = embeddingModel.embed(s1);

        List<Double> embed2 = embeddingModel.embed(s2);

        double similarity = SimpleVectorStore.EmbeddingMath.cosineSimilarity(embed1, embed2);
        System.out.println(similarity);

        double similarity2 = Similarity.phraseSimilarity("Jun 11 17:49:15 219.158.1.47 1080482: RP/0/RP1/CPU0:Jun 11 17:48:09.953 : bgp[1053]: %ROUTING-BGP-5-ADJCHANGE_DETAIL : neighbor 142.250.172.0 Down - BGP Notification received, administrative shutdown (VRF: default; AFI/SAFI: 1/1) (AS: 15169) , 这条告警什么意思？？",
                "这条告警要怎么处理？Jun 5 10:56:26 219.158.1.221 171571537: RP/2/RP0/CPU0:Jun 5 10:55:23.165 : invmgr[261]: %PLATFORM-INV-6-NODE_STATE_CHANGE : Node: 2/6/CPU0, state: BRINGDOWN");

        System.out.println(similarity2);

    }

//    @org.junit.jupiter.api.Test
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
        bool.must(QueryBuilders.match(m -> m.analyzer("ik_max_word")
                .field("keywords")
                .query(keywords)));

        nativeSearchQueryBuilder.withQuery(bool.build()._toQuery());
        return nativeSearchQueryBuilder;
    }

//    @org.junit.jupiter.api.Test
    void test() throws IOException {


        String fileName = "D:\\文档\\ainms\\alarm-keywords.xlsx";
        List<AlarmKeywords> list = EasyExcel.read(fileName).head(AlarmKeywords.class).sheet().doReadSync();

        Map<String, AtomicInteger> map = list.stream().collect(Collectors.toMap(k -> k.getKeywords(), v -> {
            return new AtomicInteger(0);
        }, (i1, i2) -> i1));

        List<String> lines = new ArrayList<>();
        for (File file : FileUtil.ls("F:\\ainx\\data\\syslog")) {
            lines.addAll(FileUtil.readLines(file, Charset.defaultCharset()));
        }


        File file = FileUtil.touch("D:\\文档\\ainms\\告警示例\\examples.md");
        BufferedWriter writer
             = new BufferedWriter(new FileWriter(file));

        for (String line : lines) {
            if (line.contains("146-yanfa-qihong")) {
                continue;
            }
            list.forEach(item -> {
                String reg = item.getKeywords();

                AtomicInteger atomicInteger = map.get(reg);
                if (line.matches(reg) && atomicInteger.get() < 3) {


                    try {
                        String data = "## " + line + "，这条告警什么意思？" +
                                System.lineSeparator() +
                                System.lineSeparator() + "\t" +
                                "对应正则表达式：" + reg + System.lineSeparator() + System.lineSeparator();
                        writer.write(data);
                        System.out.println(data);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    atomicInteger.incrementAndGet();
                }
            });

        }
        ;

    }

}
