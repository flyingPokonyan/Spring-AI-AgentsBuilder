package com.asiainfo.aiagent.app.domain.dto;

import com.asiainfo.aiagent.common.core.validate.AddGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ImportDocDto {

    @NotNull(message = "记录id不能为空", groups = { AddGroup.class })
    private Long recordId;

    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空", groups = { AddGroup.class })
    private String title;

    private String question;

    /**
     * 内容
     */
    @NotBlank(message = "内容不能为空", groups = { AddGroup.class })
    private String content;

    /**
     * 文档id
     */
    @NotNull(message = "文档id不能为空", groups = { AddGroup.class})
    private Long docId;

    private Boolean segTitleAsQuestion = false;
}
