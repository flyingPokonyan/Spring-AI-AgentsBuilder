package com.asiainfo.aiagent;

import com.alibaba.excel.EasyExcel;
import com.asiainfo.aiagent.es.domain.AlarmKeywords;
import com.asiainfo.aiagent.es.mapper.ESAlarmKeyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class AiAgentApplicationTests {

    @Autowired
    ESAlarmKeyRepository esAlarmKeyRepository;

    @Test
    void contextLoads() {
//        String fileName = "D:\\文档\\ainms\\alarm-keywords.xlsx";
//        List<AlarmKeywords> list = EasyExcel.read(fileName).head(AlarmKeywords.class).sheet().doReadSync();
//        System.out.println(list);
//        esAlarmKeyRepository.saveAll(list);
    }

}
