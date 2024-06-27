package com.asiainfo.aiagent.llm.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.dashscope.QwenChatModel;
import dev.langchain4j.model.dashscope.QwenStreamingChatModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class ChatModelConfig {



    @Value("${ai.qwen.apiKey}")
    private String qwenKey;

    @Bean(name = "qwenChatStreammodel")
    public StreamingChatLanguageModel qwenChatStreammodel(){
        return QwenStreamingChatModel.builder()
                .apiKey(qwenKey)
                .temperature(Float.valueOf("0.0"))
                .modelName("qwen2-7b-instruct")
                .build();
    }


    @Bean(name = "qwenChatmodel")
    public ChatLanguageModel qwenChatmodel(){
        return QwenChatModel.builder()
                .apiKey(qwenKey)
                .temperature(Float.valueOf("0.0"))
                .modelName("qwen2-7b-instruct")
                .build();
    }
}
