package com.asiainfo.aiagent.app.domain.dto;

import lombok.Data;

@Data
public class ResolveDto {

    /**
     * prompt id
     */
    private Long promptId;

    private Long feedbackId;

    /**
     *
     *
     */
    private String type;
}
