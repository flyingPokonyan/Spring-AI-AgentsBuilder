package com.asiainfo.aiagent.app.domain.dto;

import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.app.domain.QuestionCategory;
import com.asiainfo.aiagent.prompt.domain.PromptTemplate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Locale;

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


    private String promptTemplate;

    private String question;

    private String optimizedQuestion;

    private App app;

    private List<Long> knowledgeIds;

    private String relatedDoc;

    private String sessionId;

    private QuestionCategory category;

    private Long chatId;

    private Integer hisWindowSize;

    private String contactTemplate;

}
