package com.asiainfo.aiagent.app.consumer;

import com.asiainfo.aiagent.app.domain.AppKnowledge;
import com.asiainfo.aiagent.app.mapper.AppKnowledgeMapper;
import com.asiainfo.aiagent.common.rocketMQ.config.RocketMQConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstants.APP_KNOWLEDGE_REL_TOPIC,consumerGroup = RocketMQConstants.APP_KNOWLEDGE_REL_TOPIC)
public class AppKnowledgeRelConsumer implements RocketMQListener<Collection<Long>> {


    private final AppKnowledgeMapper appKnowledgeMapper;

    /**
     * 删除应用知识库关联
     *
     * @param message message
     */
    @Override
    public void onMessage(Collection<Long> message) {
        log.info("删除应用知识库关联,knowledgeId: {}====》",message);
        if (CollectionUtils.isEmpty(message)){
            return;
        }
        appKnowledgeMapper.delete(new LambdaQueryWrapper<AppKnowledge>()
                .in(AppKnowledge::getKnowledgeId, message));
    }
}
