package com.agents.builder.main.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class HitTestDto {

    @JsonProperty("query_text")
    private String query;

    @JsonProperty("top_number")
    private String topN;

    @JsonProperty("similarity")
    private Double similarity;

    @JsonProperty("search_mode")
    private String searchMode;

    @JsonProperty("application_id")
    private String appId;
}
