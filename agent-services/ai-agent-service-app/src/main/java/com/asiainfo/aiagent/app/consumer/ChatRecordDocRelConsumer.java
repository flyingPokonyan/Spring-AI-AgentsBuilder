package com.asiainfo.aiagent.app.consumer;


import com.asiainfo.aiagent.app.domain.ChatRecordsDocs;
import com.asiainfo.aiagent.app.mapper.ChatRecordsDocsMapper;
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
@RocketMQMessageListener(topic = RocketMQConstants.CHAT_RECORD_DOC_REL_TOPIC,consumerGroup = RocketMQConstants.CHAT_RECORD_DOC_REL_TOPIC)
public class ChatRecordDocRelConsumer  implements RocketMQListener<Collection<Long>> {


    private final ChatRecordsDocsMapper chatRecordsDocsMapper;

    /**
     * 删除对话记录与文档关联
     *
     * @param message message
     */
    @Override
    public void onMessage(Collection<Long> message) {
        log.info("删除对话记录与文档关联,segmentId: {}====》",message);
        if (CollectionUtils.isEmpty(message)){
            return;
        }
        chatRecordsDocsMapper.delete(new LambdaQueryWrapper<ChatRecordsDocs>()
                .in(ChatRecordsDocs::getSegId, message));
    }
}
