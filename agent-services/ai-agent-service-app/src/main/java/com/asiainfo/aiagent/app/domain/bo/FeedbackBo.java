package com.asiainfo.aiagent.app.domain.bo;

import com.asiainfo.aiagent.app.domain.Feedback;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 反馈业务对象 app_feedback
 *
 * @author Yang Chao
 * @date 2024-06-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = Feedback.class, reverseConvertGenerate = false)
public class FeedbackBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 问题
     */
    @NotBlank(message = "问题不能为空", groups = { AddGroup.class, EditGroup.class })
    private String question;

    /**
     * 回答
     */
    @NotBlank(message = "回答不能为空", groups = { AddGroup.class, EditGroup.class })
    private String answer;

    /**
     * 状态，0：待解决，1：已解决
     */
    @NotNull(message = "状态，0：待解决，1：已解决不能为空", groups = { AddGroup.class, EditGroup.class })
    private Integer status;
    /**
     * 描述
     */
    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String descr;

    /**
     * 应用id
     */
    @NotNull(message = "应用id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long appId;

    /**
     * 类型
     */
    @NotBlank(message = "类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String type;

    /**
     * 文档id
     */
    @NotNull(message = "文档id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long docId;


    @NotBlank(message = "文档段id不能为空", groups = { AddGroup.class})
    private String segIds;


    private Long promptId;


}
