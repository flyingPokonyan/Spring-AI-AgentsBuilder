package com.asiainfo.aiagent.knowledge.consumer;


import com.alibaba.fastjson2.JSON;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.rocketMQ.config.RocketMQConstants;
import com.asiainfo.aiagent.knowledge.domain.bo.StoreDocSegBo;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstants.DOC_EMBED_TOPIC,consumerGroup = RocketMQConstants.DOC_EMBED_TOPIC)
public class DocEmbedConsumer implements RocketMQListener<List<StoreDocSegBo>> {

    private final VectorStore vectorStore;


    @Override
    public void onMessage(List<StoreDocSegBo> docSegs) {
        if (CollectionUtils.isEmpty(docSegs))return;

        log.info("监听到文档向量化消息: COUNT:{} DETAILS: {} =================》",docSegs.size(), JSON.toJSONString(docSegs));
        Boolean insert = docSegs.get(0).getInsert();

        List<Document> documents = DocUtil.storeDocSeg2Documents(docSegs);
        if (!insert) {
            List<String> blockIds = docSegs.stream().map(StoreDocSegBo::getBlockId).collect(Collectors.toList());
            vectorStore.delete(blockIds).orElseThrow(()->new ServiceException("文档向量化失败"));
        }
        vectorStore.add(documents);
        log.info("文档向量化完成===========》");
    }
}
