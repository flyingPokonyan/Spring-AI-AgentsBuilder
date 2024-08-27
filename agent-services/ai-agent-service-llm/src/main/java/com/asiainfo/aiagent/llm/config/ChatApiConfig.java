package com.asiainfo.aiagent.llm.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.ollama.OllamaConnectionProperties;
import org.springframework.ai.autoconfigure.openai.OpenAiChatProperties;
import org.springframework.ai.autoconfigure.openai.OpenAiConnectionProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.OkHttp3ClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;


@Configuration
@Slf4j
@RequiredArgsConstructor
public class ChatApiConfig {


    private final OllamaConnectionProperties ollamaConnectionProperties;

    private final OpenAiConnectionProperties openAiConnectionProperties;

    @Value("${spring.ai.connectTimeout}")
    private Integer connectTimeout;

    @Value("${spring.ai.readTimeout}")
    private Integer readTimeout;


    @Bean
    public OllamaApi ollamaApi() {
        OkHttp3ClientHttpRequestFactory factory = new OkHttp3ClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        return new OllamaApi(ollamaConnectionProperties.getBaseUrl(),RestClient.builder(new RestTemplate(factory)));
    }

    @Bean
    public OpenAiApi openAiApi() {
        OkHttp3ClientHttpRequestFactory factory = new OkHttp3ClientHttpRequestFactory();
        factory.setConnectTimeout(360000);
        factory.setReadTimeout(360000);
        factory.setWriteTimeout(360000);
        return new OpenAiApi(openAiConnectionProperties.getBaseUrl(),
                openAiConnectionProperties.getApiKey(),
                RestClient.builder(new RestTemplate(factory)),
                WebClient.builder()
                        .baseUrl(openAiConnectionProperties.getBaseUrl()));
    }

    @Bean
    public OpenAiChatModel openAiChatModel(OpenAiChatProperties properties) {

        return new OpenAiChatModel(openAiApi(),properties.getOptions());
    }


    @Bean(name = "openAiChatClient")
    public ChatClient openAiChatClient(OpenAiChatProperties properties) {
        return ChatClient.builder(openAiChatModel(properties))
                .build();
    }


}

