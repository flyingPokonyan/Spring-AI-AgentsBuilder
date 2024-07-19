/**
 * Copyright 2024 Yang Chao
 */

package com.asiainfo.llm.sdk.asiainfocloud.param;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Auto-generated: 2024-07-18 21:08:15
 *
 * @author Yang Chao
 * 
 */
@Data
public class Usage {

	@JsonProperty("prompt_tokens")
	private long promptTokens;
	@JsonProperty("total_tokens")
	private long totalTokens;
	@JsonProperty("completion_tokens")
	private long completionTokens;
}
