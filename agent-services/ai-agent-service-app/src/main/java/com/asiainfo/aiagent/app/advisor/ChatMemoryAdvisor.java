package com.asiainfo.aiagent.app.advisor;

import com.asiainfo.aiagent.app.constants.ChatSettings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.MessageAggregator;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.asiainfo.aiagent.app.constants.ChatSettings.MEMORY_HISTORY;
import static com.asiainfo.aiagent.app.constants.ChatSettings.QUESTION_ANSWER_ID;
import static org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS;

@Slf4j
public class ChatMemoryAdvisor extends MessageChatMemoryAdvisor {
    public ChatMemoryAdvisor(ChatMemory chatMemory) {
        super(chatMemory);
    }

    public ChatMemoryAdvisor(ChatMemory chatMemory, String defaultConversationId, int chatHistoryWindowSize) {
        super(chatMemory, defaultConversationId, chatHistoryWindowSize);
    }
    @Override
    public AdvisedRequest adviseRequest(AdvisedRequest request, Map<String, Object> context) {

        String conversationId = this.doGetConversationId(context);

        int chatMemoryRetrieveSize = this.doGetChatMemoryRetrieveSize(context);

        // 2. Advise the request messages list.
        List<Message> advisedMessages = new ArrayList<>(request.messages());

        // 1. Retrieve the chat memory for the current conversation.
        Boolean memoryHistory = (Boolean) context.get(MEMORY_HISTORY);

        if (memoryHistory){
            log.info("开启上下文记忆");
            List<Message> memoryMessages = this.getChatMemoryStore().get(conversationId, chatMemoryRetrieveSize);

            advisedMessages.addAll(memoryMessages);
        }

        // 3. Create a new request with the advised messages.
        AdvisedRequest advisedRequest = AdvisedRequest.from(request).withMessages(advisedMessages).build();

        // 4. Add the new user input to the conversation memory.
        UserMessage userMessage = new UserMessage(request.userText(), request.media());
        Map<String, Object> metadata = userMessage.getMetadata();
        metadata.putAll(context);

        this.getChatMemoryStore().add(this.doGetConversationId(context), userMessage);

        return advisedRequest;
    }

    @Override
    public Flux<ChatResponse> adviseResponse(Flux<ChatResponse> fluxChatResponse, Map<String, Object> context) {

        long startTime = (long) context.get(ChatSettings.START_TIME);

        context.put(ChatSettings.SPEND_TIME,System.currentTimeMillis()-startTime);

        return new MessageAggregator().aggregate(fluxChatResponse, chatResponse -> {
            List<Message> assistantMessages = chatResponse.getResults()
                    .stream()
                    .map(g -> (Message) g.getOutput())
                    .toList();

            this.getChatMemoryStore().add(this.doGetConversationId(context), assistantMessages);
        });
    }


    public ChatResponse adviseResponse(ChatResponse chatResponse, Map<String, Object> context) {

        List<Message> assistantMessages = chatResponse.getResults().stream().map(g -> (Message) g.getOutput()).toList();

        this.getChatMemoryStore().add(this.doGetConversationId(context), assistantMessages);

        chatResponse.getMetadata().putAll(context);
        return chatResponse;
    }
}
