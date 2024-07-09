package com.asiainfo.aiagent.app.domain.bo;

import com.asiainfo.aiagent.app.domain.AppFeedbackDocs;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 反馈关联文档业务对象 app_feedback_docs
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = AppFeedbackDocs.class, reverseConvertGenerate = false)
public class AppFeedbackDocsBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 文档段落id
     */
    @NotNull(message = "文档段落id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long segId;

    /**
     * 知识库id
     */
    @NotNull(message = "知识库id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long knowledgeId;

    /**
     * 文档id
     */
    @NotNull(message = "文档id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long docId;

    /**
     * 反馈id
     */
    @NotNull(message = "反馈id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long feedbackId;


}
