package com.asiainfo.aiagent.es.mapper;

import com.asiainfo.aiagent.es.domain.AlarmKeywords;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ESAlarmKeyRepository extends ElasticsearchRepository<AlarmKeywords, String> {

    List<AlarmKeywords> getByKeywords(String keywords);

}
