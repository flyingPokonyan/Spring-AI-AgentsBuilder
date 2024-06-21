package com.asiainfo.aiagent.main.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.dashscope.QwenChatModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class ChatModelConfig {

    @Value("${ai.zhipu.apiKey}")
    private String zhipuKey;

    @Value("${ai.qwen.apiKey}")
    private String qwenKey;

//    @Bean(name = "zhipuChatmodel")
//    public ChatLanguageModel zhipuChatmodel(){
//        return ZhipuAiChatModel.builder()
//                .apiKey(zhipuKey)
//                .model("glm-4")
//                .build();
//    }

    @Bean(name = "qwenChatmodel")
    public ChatLanguageModel qwenChatmodel(){
        return QwenChatModel.builder()
                .apiKey(qwenKey)
                .temperature(Float.valueOf("0.0"))
                .modelName("qwen2-7b-instruct")
                .build();
    }
}
