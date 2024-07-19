/**
 * Copyright 2024 Yang Chao
 */

package com.asiainfo.llm.sdk.asiainfocloud.param;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * generation param
 *
 * @author Angus
 * @date 2024/07/16
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenerationParam {

    private String model;
    private String messages;

    private String prompt;
	private int logprobs;
	private boolean echo;
	private String suffix;
    private double temperature;
    @JsonProperty("top_p")
    private int topP;
    @JsonProperty("top_k")
    private int topK;
    private int n;
    @JsonProperty("max_tokens")
    private int maxTokens;
    private String stop;
    private boolean stream;
    @JsonProperty("presence_penalty")
    private int presencePenalty;
    @JsonProperty("frequency_penalty")
    private int frequencyPenalty;
    private String user;
    @JsonProperty("repetition_penalty")
    private int repetitionPenalty;
	@JsonProperty("use_beam_search")
	private boolean useBeamSearch;
	@JsonProperty("best_of")
	private int bestOf;




}
