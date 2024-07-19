package com.asiainfo.llm.sdk.asiainfocloud;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

@Data
@ConfigurationProperties(prefix = AsiainfoCloudAiProperties.CONFIG_PREFIX)
public class AsiainfoCloudAiProperties {
    public static final String CONFIG_PREFIX = "spring.ai.asiainfo-cloud";
    private String apiKey;
    private String baseUrl;
    private Boolean enabled;
    @NestedConfigurationProperty
    private AsiainfoCloudAiChatOptions chat = new AsiainfoCloudAiChatOptions();
    @NestedConfigurationProperty
    private AsiainfoCloudAiEmbeddingOptions embedding = new AsiainfoCloudAiEmbeddingOptions();
    @NestedConfigurationProperty
    private AsiainfoCloudAiImageOptions image = new AsiainfoCloudAiImageOptions();
}
