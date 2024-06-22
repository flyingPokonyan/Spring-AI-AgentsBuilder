package com.asiainfo.aiagent.main.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.autoconfigure.ollama.OllamaConnectionProperties;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.OkHttp3ClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;


@Configuration
@Slf4j
@RequiredArgsConstructor
public class OllamaApiConfig {


    private final OllamaConnectionProperties properties;

    @Value("${spring.ai.ollama.connectTimeout}")
    private Integer connectTimeout;

    @Value("${spring.ai.ollama.readTimeout}")
    private Integer readTimeout;


    @Bean
    public OllamaApi ollamaApi() {
        OkHttp3ClientHttpRequestFactory factory = new OkHttp3ClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        return new OllamaApi(properties.getBaseUrl(),RestClient.builder(new RestTemplate(factory)));
    }


}

