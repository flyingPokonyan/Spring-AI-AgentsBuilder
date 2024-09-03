package com.asiainfo.aiagent.knowledge.consumer;


import cn.hutool.core.collection.CollUtil;
import com.asiainfo.aiagent.common.core.enums.EnableStatus;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import com.asiainfo.aiagent.common.rocketMQ.config.RocketMQConstants;
import com.asiainfo.aiagent.common.web.enums.BusinessType;
import com.asiainfo.aiagent.knowledge.domain.BizDocument;
import com.asiainfo.aiagent.knowledge.domain.StoreDoc;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocMapper;
import com.asiainfo.aiagent.knowledge.mapper.StoreDocSegMapper;
import com.asiainfo.aiagent.knowledge.service.IStoreDocSegService;
import com.asiainfo.aiagent.knowledge.utils.DocUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQPushConsumerLifecycleListener;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
@Slf4j
@RocketMQMessageListener(consumeMode = ConsumeMode.ORDERLY,topic = RocketMQConstants.DOC_EMBED_TOPIC,consumerGroup = RocketMQConstants.DOC_EMBED_TOPIC)
public class DocEmbedConsumer implements RocketMQListener<List<BizDocument>>, RocketMQPushConsumerLifecycleListener {

    private final VectorStore vectorStore;

    private final StoreDocMapper docMapper;


    @Override
    public void onMessage(List<BizDocument> bizDocuments) {
        if (CollectionUtils.isEmpty(bizDocuments))return;

        try {
            consume(bizDocuments);
        } catch (Exception e) {
            log.error("向量库更新失败",e);
            failHandle(bizDocuments);

            // todo 发送告警邮件
            throw new RuntimeException(e);
        }
    }

    private void failHandle(List<BizDocument> bizDocuments) {
        BusinessType optType = bizDocuments.get(0).getOptType();
        if (BusinessType.INSERT.equals(optType)){
            List<StoreDoc> docList = bizDocuments.stream().map(item -> {
                StoreDoc doc = new StoreDoc();
                doc.setId(item.getDocId());
                doc.setStatus(EnableStatus.DISABLE.getCode());
                return doc;
            }).collect(Collectors.toList());
            docMapper.updateBatchById(CollUtil.distinct(docList, StoreDoc::getId,false));
        }
    }

    private void consume(List<BizDocument> bizDocuments) {
        log.info("监听到文档向量化消息: COUNT:{} DETAILS: {} =================》", bizDocuments.size(), bizDocuments.stream().map(BizDocument::getDocumentId).collect(Collectors.toList()));
        BusinessType optType = bizDocuments.get(0).getOptType();
        List<Document> documents = DocUtil.storeDocSeg2Documents(bizDocuments);
        switch (optType){
            case INSERT:
                log.info("添加文档");
                vectorStore.add(documents);
                break;
            case UPDATE:
                log.info("更新文档");
                List<String> documentIds = bizDocuments.stream().map(item->item.getDocumentId()).collect(Collectors.toList());
                vectorStore.delete(documentIds).orElseThrow(()->new ServiceException("向量库文档删除失败"));
                vectorStore.add(documents);
                break;
            case DELETE:
                log.info("删除文档");
                List<String> documentIds1 = bizDocuments.stream().map(item->item.getDocumentId()).collect(Collectors.toList());
                vectorStore.delete(documentIds1).orElseThrow(()->new ServiceException("向量库文档删除失败"));
                break;
            default:
                log.error("向量化文档未知操作");
                return;
        }
        log.info("向量库更新完成===========》");
        successHandle(bizDocuments);
    }

    private void successHandle(List<BizDocument> bizDocuments) {
        BusinessType optType = bizDocuments.get(0).getOptType();
        if (BusinessType.INSERT.equals(optType)){
            List<StoreDoc> docList = bizDocuments.stream().map(item -> {
                StoreDoc doc = new StoreDoc();
                doc.setId(item.getDocId());
                doc.setStatus(EnableStatus.ENABLE.getCode());
                return doc;
            }).collect(Collectors.toList());
            docMapper.updateBatchById(CollUtil.distinct(docList, StoreDoc::getId,false));
        }
    }

    @Override
    public void prepareStart(DefaultMQPushConsumer consumer) {
        // 设置最大重试次数
        consumer.setMaxReconsumeTimes(2);

    }
}
