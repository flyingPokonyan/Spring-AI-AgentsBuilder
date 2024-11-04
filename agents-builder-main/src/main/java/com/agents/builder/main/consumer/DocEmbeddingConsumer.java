package com.agents.builder.main.consumer;


import cn.hutool.core.collection.CollUtil;
import com.agents.builder.common.ai.strategy.context.EmbeddingModelBuilderContext;
import com.agents.builder.common.ai.vector.VectorStoreBuilder;
import com.agents.builder.common.core.enums.EnableStatus;
import com.agents.builder.common.core.exception.ServiceException;
import com.agents.builder.common.rocketMQ.config.RocketMQConstants;
import com.agents.builder.common.web.enums.BusinessType;
import com.agents.builder.main.domain.EmbedDocument;
import com.agents.builder.main.domain.vo.DatasetVo;
import com.agents.builder.main.domain.vo.ModelVo;
import com.agents.builder.main.mapper.DatasetMapper;
import com.agents.builder.main.mapper.DocumentMapper;
import com.agents.builder.main.mapper.ModelMapper;
import com.agents.builder.main.util.DocConvert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQPushConsumerLifecycleListener;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.MilvusVectorStore;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
@Slf4j
@RocketMQMessageListener(consumeMode = ConsumeMode.ORDERLY,topic = RocketMQConstants.DOC_EMBED_TOPIC,consumerGroup = RocketMQConstants.DOC_EMBED_TOPIC)
public class DocEmbeddingConsumer implements RocketMQListener<List<EmbedDocument>>, RocketMQPushConsumerLifecycleListener {

    private final DocumentMapper documentMapper;

    private final DatasetMapper datasetMapper;

    private final ModelMapper modelMapper;

    private final VectorStoreBuilder vectorStoreBuilder;


    @Override
    public void onMessage(List<EmbedDocument> bizDocuments) {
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

    private void failHandle(List<EmbedDocument> bizDocuments) {
        BusinessType optType = bizDocuments.get(0).getOptType();
        if (BusinessType.INSERT.equals(optType)){
            updateDocStatus(bizDocuments,EnableStatus.DISABLE.getCode());
        }
    }

    private void updateDocStatus(List<EmbedDocument> bizDocuments,Integer status) {
        List<com.agents.builder.main.domain.Document> docList = bizDocuments.stream().map(item -> {
            com.agents.builder.main.domain.Document doc = new com.agents.builder.main.domain.Document();
            doc.setId(item.getDocId());
            doc.setStatus(status);
            return doc;
        }).collect(Collectors.toList());
        documentMapper.updateBatchById(CollUtil.distinct(docList, com.agents.builder.main.domain.Document::getId,false));
    }

    private void consume(List<EmbedDocument> bizDocuments) {
        log.info("监听到文档向量化消息: COUNT:{} DETAILS: {} =================》", bizDocuments.size(), bizDocuments.stream().map(EmbedDocument::getDocumentId).collect(Collectors.toList()));
        BusinessType optType = bizDocuments.get(0).getOptType();
        Long datasetId = bizDocuments.get(0).getDatasetId();
        DatasetVo datasetVo = datasetMapper.selectVoById(datasetId);
        ModelVo modelVo = modelMapper.selectVoById(datasetVo.getEmbeddingModeId());

        MilvusVectorStore vectorStore = vectorStoreBuilder.build(modelVo.getProvider(), modelVo.getModelName(), modelVo.getCredential().getApiBase(), modelVo.getCredential().getApiKey(), "text_" + datasetId, null, false);

        List<Document> documents = DocConvert.convertDocuments(bizDocuments);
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

    private void successHandle(List<EmbedDocument> bizDocuments) {
        BusinessType optType = bizDocuments.get(0).getOptType();
        if (BusinessType.INSERT.equals(optType)){
            updateDocStatus(bizDocuments,EnableStatus.ENABLE.getCode());
        }
    }

    @Override
    public void prepareStart(DefaultMQPushConsumer consumer) {
        // 设置最大重试次数
        consumer.setMaxReconsumeTimes(3);

    }
}
