/**
 * Copyright 2024 ${revision}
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
public class Choices {

	private int index;
	private Message message;
	@JsonProperty("finish_reason")
	private String finishReason;

	public void setIndex(int index) {
		this.index = index;
	}
	public int getIndex() {
		return this.index;
	}
	public void setMessage(Message message) {
		this.message = message;
	}
	public Message getMessage() {
		return this.message;
	}
	public void setFinishReason(String finishReason) {
		this.finishReason = finishReason;
	}
	public String getFinishReason() {
		return this.finishReason;
	}
}
