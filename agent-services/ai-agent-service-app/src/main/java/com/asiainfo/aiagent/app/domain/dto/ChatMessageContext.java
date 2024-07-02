package com.asiainfo.aiagent.app.domain.dto;

import com.asiainfo.aiagent.prompt.domain.PromptTemplate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * chat message context
 *
 * @author Angus
 * @date 2024/07/02
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageContext {

    private PromptTemplate promptTemplate;

    private String question;

    private String relatedDoc;

}
