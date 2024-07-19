package com.asiainfo.llm.sdk.asiainfocloud;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.ai.embedding.EmbeddingOptions;


@Data
@Accessors(chain = true)
public class AsiainfoCloudAiEmbeddingOptions implements EmbeddingOptions {
    @JsonProperty("model")
    private String model;
}
