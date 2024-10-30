package com.asiainfo.aiagent.app.memory;

import cn.hutool.core.collection.CollectionUtil;
import com.asiainfo.aiagent.app.advisor.ChatMemoryAdvisor;
import com.asiainfo.aiagent.app.constants.ChatSettings;
import com.asiainfo.aiagent.app.domain.ChatRecords;
import com.asiainfo.aiagent.knowledge.domain.AppChatRecordsDocs;
import com.asiainfo.aiagent.app.enums.MessageEnum;
import com.asiainfo.aiagent.knowledge.mapper.ChatRecordsDocsMapper;
import com.asiainfo.aiagent.app.service.IChatRecordsService;
import com.asiainfo.aiagent.knowledge.constants.DocMetaData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AbstractMessage;
import org.springframework.ai.chat.messages.Media;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static com.asiainfo.aiagent.app.constants.ChatSettings.*;
import static com.asiainfo.aiagent.app.enums.MessageEnum.toSpringMessageType;
import static org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS;
import static org.springframework.ai.vectorstore.MilvusVectorStore.DISTANCE_FIELD_NAME;

@Component
@RequiredArgsConstructor
@Slf4j
public class AiMessageChatMemory implements ChatMemory {

    private final IChatRecordsService chatRecordsService;

    private final ChatRecordsDocsMapper chatRecordsDocsMapper;

    public static final Integer DEFAULT_HIS_WINDOW_SIZE = 5;

    private static Map<String, List<Message>> CONVERSATION_CACHE = new ConcurrentHashMap<>();

    @Override
    public void add(String conversationId, List<Message> messages) {
        if (!CONVERSATION_CACHE.containsKey(conversationId)){
            CONVERSATION_CACHE.put(conversationId,new ArrayList<Message>());
        }
        for (Message message : messages) {
            if (MessageEnum.USER.getKey().equals(message.getMessageType().getValue())){
                CONVERSATION_CACHE.get(conversationId).add(message);
            }
            if (MessageEnum.AI.getKey().equals(message.getMessageType().getValue())){
                Message userMsg = CollectionUtil.findOne(CONVERSATION_CACHE.get(conversationId), msg -> MessageEnum.USER.getKey().equals(msg.getMessageType().getValue()));
                CONVERSATION_CACHE.get(conversationId).clear();
                saveMessage(conversationId,message, userMsg);
            }
        }
    }

    private void saveMessage(String conversationId ,Message aiMessage, Message userMsg){
        log.info("持久化对话与文档关联");
        String question = (String) userMsg.getMetadata().get(QUESTION);
        ChatRecords chatRecords = ChatRecords.builder()
                .id((Long) userMsg.getMetadata().get(QUESTION_ANSWER_ID))
                .question(question)
                .optimizedQuestion(Optional.ofNullable((String) userMsg.getMetadata().get(OPTIMIZED_QUESTION)).orElse(question))
                .prompt(userMsg.getContent())
                .qCategoryId((Long) userMsg.getMetadata().get(ChatSettings.QUESTION_CATEGORY_ID))
                .answer(aiMessage.getContent())
                .appId((Long) userMsg.getMetadata().get(ChatSettings.APP_ID))
//                .spendTime(Integer.valueOf(userMsg.getMetadata().get(ChatSettings.SPEND_TIME).toString()))
                .sessionId(conversationId)
                .build();
        chatRecordsService.save(chatRecords);

        // 添加文档关联
        List<Document> documents = (List<Document>) userMsg.getMetadata().get(RETRIEVED_DOCUMENTS);

        if (CollectionUtils.isEmpty(documents)){
            log.warn("未命中文档");
            return;
        }

        log.info("命中：{}篇文档",documents.size());
        chatRecordsDocsMapper.insertBatch(doc2ChatRecordsDocs(chatRecords.getId(),documents));
    }

    private Collection<AppChatRecordsDocs> doc2ChatRecordsDocs(Long chatId, List<Document> documents) {


        return documents.stream().map(doc->{
            Map<String, Object> metadata = doc.getMetadata();
            AppChatRecordsDocs appChatRecordsDocs = new AppChatRecordsDocs();
            appChatRecordsDocs.setChatId(chatId);
            appChatRecordsDocs.setKnowledgeId(Long.valueOf((String) metadata.get(DocMetaData.METADATA_KNOWLEDGE_ID)));
            appChatRecordsDocs.setDocId(Long.valueOf((String) metadata.get(DocMetaData.METADATA_PARENT_DOC_ID)));
            appChatRecordsDocs.setSegId(Long.valueOf((String) metadata.get(DocMetaData.METADATA_SEGMENT_ID)));
            Float distance = (Float) metadata.get(DISTANCE_FIELD_NAME);
            BigDecimal decimal = BigDecimal.valueOf((1 - distance));

            appChatRecordsDocs.setSimilarity(decimal.setScale(2, RoundingMode.HALF_UP).doubleValue());
            return appChatRecordsDocs;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Message> get(String conversationId, int lastN) {
        List<ChatRecords> recordsList = chatRecordsService.getLastBySessionId(conversationId, lastN);
        if (CollectionUtils.isEmpty(recordsList)){
            return new ArrayList<>();
        }
        CollectionUtil.reverse(recordsList);
        List<Message> messages = new ArrayList<>();
        for (ChatRecords chatRecords : recordsList) {
            if (StringUtils.hasText(chatRecords.getQuestion())&& StringUtils.hasText(chatRecords.getAnswer())) {
                messages.addAll(toSpringAiMessage(chatRecords));
            }
        }
        return messages;
    }

    @Override
    public void clear(String conversationId) {

    }



    public void useChatHistory(ChatClient.AdvisorSpec advisorSpec, String sessionId,Integer hisWindowSize) {
        // 1. 如果需要存储会话和消息到数据库，自己可以实现ChatMemory接口，这里使用自己实现的AiMessageChatMemory，数据库存储。
        // 2. 传入会话id，MessageChatMemoryAdvisor会根据会话id去查找消息。
        // 3. 只需要携带最近10条消息
        // MessageChatMemoryAdvisor会在消息发送给大模型之前，从ChatMemory中获取会话的历史消息，然后一起发送给大模型。
        advisorSpec.advisors(new ChatMemoryAdvisor(this, sessionId, Optional.ofNullable(hisWindowSize).orElse(DEFAULT_HIS_WINDOW_SIZE)));
    }


    public static List<Message> toSpringAiMessage(ChatRecords chatRecords) {
        List<Media> mediaList = new ArrayList<>();

        return List.of(new DefaultMessage(toSpringMessageType(MessageEnum.USER.getKey()), chatRecords.getQuestion(), mediaList),
                new DefaultMessage(toSpringMessageType(MessageEnum.AI.getKey()), chatRecords.getAnswer(), mediaList));
    }

    public static class DefaultMessage extends AbstractMessage {
        protected DefaultMessage(MessageType messageType, String textContent, List<Media> media) {
            super(messageType, textContent, media);
        }
    }

}
