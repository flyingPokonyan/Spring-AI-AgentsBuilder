package com.asiainfo.llm.sdk.asiainfocloud.api;


import com.asiainfo.llm.sdk.asiainfocloud.AsiainfoCloudAiProperties;
import com.asiainfo.llm.sdk.asiainfocloud.param.GenerationParam;
import com.asiainfo.llm.sdk.asiainfocloud.param.GenerationResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.OkHttp3ClientHttpRequestFactory;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
public class AsiainfoCloudAiApi {


    private final WebClient webClient;

    private final RestClient restClient;

    private final ResponseErrorHandler responseErrorHandler;

    private final String apiKey;

    public AsiainfoCloudAiApi(String apiKey, AsiainfoCloudAiProperties properties) {
        this.apiKey = apiKey;

        responseErrorHandler = new AsiainfoCloudResponseErrorHandler();

        Consumer<HttpHeaders> defaultHeaders = headers -> {
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        };
        // webClient
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeaders(defaultHeaders)
                .build();
        // restclient
        OkHttp3ClientHttpRequestFactory factory = new OkHttp3ClientHttpRequestFactory();
        factory.setConnectTimeout(360000);
        factory.setReadTimeout(360000);

        RestTemplate restTemplate = new RestTemplate(factory);
        setCharset(restTemplate);
        this.restClient = RestClient.builder(restTemplate)
                .baseUrl(properties.getBaseUrl())
                .defaultHeaders(defaultHeaders).build();
    }

    @SneakyThrows
    public GenerationResponse chatCompletion(GenerationParam generationParam) {
        generationParam.setStream(false);
        return restClient.post()
                .uri("/v1/chat/completions")
                .body(generationParam)
                .retrieve()
                .onStatus(this.responseErrorHandler)
                .body(GenerationResponse.class);
    }

    private void setCharset(RestTemplate restTemplate) {
        List<HttpMessageConverter<?>> messageConverters = restTemplate.getMessageConverters();
        for (HttpMessageConverter messageConverter : messageConverters) {
            if (messageConverter instanceof StringHttpMessageConverter) {
                ((StringHttpMessageConverter) messageConverter).setDefaultCharset(StandardCharsets.UTF_8);
            }
            if (messageConverter instanceof MappingJackson2HttpMessageConverter){
                ((MappingJackson2HttpMessageConverter) messageConverter).setDefaultCharset(StandardCharsets.UTF_8);
            }
        }
    }


    @SneakyThrows
    public Flux<GenerationResponse> chatCompletionStream(GenerationParam generationParam) {
        generationParam.setStream(true);
        return webClient.post()
                .uri("/v1/chat/completions")
                .body(Mono.just(generationParam), GenerationParam.class)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(GenerationResponse.class)
                .handle((data, sink) -> {
                    sink.next(data);
                });
    }
//
//    @SneakyThrows
//    public MultiModalConversationResult vlChatCompletion(MultiModalConversationParam param) {
//        MultiModalConversation conv = new MultiModalConversation();
//        return conv.call(param);
//    }
//
//    @SneakyThrows
//    public Flowable<MultiModalConversationResult> vlChatCompletionStream(MultiModalConversationParam param) {
//        MultiModalConversation conv = new MultiModalConversation();
//        return conv.streamCall(param);
//    }

//    @SneakyThrows
//    public TextEmbeddingResult embedding(TextEmbeddingParam embeddingParam) {
//        TextEmbedding textEmbedding = new TextEmbedding();
//        return textEmbedding.call(embeddingParam);
//    }

    public Boolean isToolFunctionCall(GenerationResponse result) {
        return !CollectionUtils.isEmpty(result.getChoices())
                && result.getChoices().get(0).getMessage() != null;
    }

    public Boolean isToolFunctionCallFinish(GenerationResponse result) {
        String finishReason = result.getChoices().get(0).getFinishReason();
        return isToolFunctionCall(result) && finishReason != null && finishReason.equalsIgnoreCase("tool_calls");
    }


    private static class AsiainfoCloudResponseErrorHandler implements ResponseErrorHandler {

        @Override
        public boolean hasError(ClientHttpResponse response) throws IOException {
            return response.getStatusCode().isError();
        }

        @Override
        public void handleError(ClientHttpResponse response) throws IOException {
            if (response.getStatusCode().isError()) {
                int statusCode = response.getStatusCode().value();
                String statusText = response.getStatusText();
                String message = StreamUtils.copyToString(response.getBody(), java.nio.charset.StandardCharsets.UTF_8);
                log.warn(String.format("[%s] %s - %s", statusCode, statusText, message));
                throw new RuntimeException(String.format("[%s] %s - %s", statusCode, statusText, message));
            }
        }

    }
}
