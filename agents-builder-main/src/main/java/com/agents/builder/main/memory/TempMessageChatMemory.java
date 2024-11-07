package com.agents.builder.main.memory;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TempMessageChatMemory implements ChatMemory {

    public static final Integer DEFAULT_HIS_WINDOW_SIZE = 1;



    private static Map<String, List<Message>> CONVERSATION_CACHE = new ConcurrentHashMap<>();

    @Override
    public void add(String conversationId, List<Message> messages) {

    }

    @Override
    public List<Message> get(String conversationId, int lastN) {
        return null;
    }

    @Override
    public void clear(String conversationId) {

    }
}
