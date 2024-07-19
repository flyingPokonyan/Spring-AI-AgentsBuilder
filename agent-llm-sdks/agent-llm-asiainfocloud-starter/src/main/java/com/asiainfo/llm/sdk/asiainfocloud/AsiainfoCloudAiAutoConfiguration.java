package com.asiainfo.llm.sdk.asiainfocloud;


import com.asiainfo.llm.sdk.asiainfocloud.api.AsiainfoCloudAiApi;
import org.springframework.ai.model.function.FunctionCallbackContext;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@AutoConfiguration
@Configuration
@EnableConfigurationProperties(AsiainfoCloudAiProperties.class)
public class AsiainfoCloudAiAutoConfiguration {


//    @Bean
//    @ConditionalOnProperty(prefix = AsiainfoCloudAiProperties.CONFIG_PREFIX, name = "enabled", havingValue = "TRUE")
//    @Primary
//    public AsiainfoCloudAiEmbeddingModel asiainfocloudAiEmbeddingModel(AsiainfoCloudAiApi asiainfoCloudAiApi, AsiainfoCloudAiProperties properties) {
//        return new AsiainfoCloudAiEmbeddingModel(asiainfoCloudAiApi, properties.getEmbedding());
//    }
//
//    @ConditionalOnProperty(prefix = AsiainfoCloudAiProperties.CONFIG_PREFIX, name = "enabled", havingValue = "TRUE")
//    @Bean
//    public AsiainfoCloudAiVLChatModel asiainfocloudAiVLChatModel(AsiainfoCloudAiApi asiainfoCloudAiApi, AsiainfoCloudAiProperties properties) {
//        return new AsiainfoCloudAiVLChatModel(asiainfoCloudAiApi, properties.getChat());
//    }

    @ConditionalOnProperty(prefix = AsiainfoCloudAiProperties.CONFIG_PREFIX, name = "enabled", havingValue = "TRUE")
    @Bean
    public AsiainfoCloudAiChatModel asiainfocloudAiChatModel(FunctionCallbackContext functionCallbackContext, AsiainfoCloudAiApi asiainfoCloudAiApi, AsiainfoCloudAiProperties properties) {
        return new AsiainfoCloudAiChatModel(functionCallbackContext, asiainfoCloudAiApi, properties.getChat());
    }

    @ConditionalOnProperty(prefix = AsiainfoCloudAiProperties.CONFIG_PREFIX, name = "enabled", havingValue = "TRUE")
    @Bean
    public AsiainfoCloudAiApi asiainfocloudAiApi(AsiainfoCloudAiProperties properties) {
        return new AsiainfoCloudAiApi(properties.getApiKey(),properties);
    }

//    @ConditionalOnProperty(prefix = AsiainfoCloudAiProperties.CONFIG_PREFIX, name = "enabled", havingValue = "TRUE")
//    @Bean
//    public AsiainfoCloudAiImageApi asiainfocloudAiImageApi(AsiainfoCloudAiProperties properties) {
//        return new AsiainfoCloudAiImageApi(properties.getApiKey());
//    }

    @Bean
    @ConditionalOnMissingBean
    public FunctionCallbackContext springAiFunctionManager(ApplicationContext context) {
        FunctionCallbackContext manager = new FunctionCallbackContext();
        manager.setApplicationContext(context);
        return manager;
    }
}
