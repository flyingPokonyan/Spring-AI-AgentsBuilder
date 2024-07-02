package com.asiainfo.aiagent.app.domain.bo;

import com.asiainfo.aiagent.app.domain.QuestionCategory;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 问题类型业务对象 app_question_category
 *
 * @author Yang Chao
 * @date 2024-07-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = QuestionCategory.class, reverseConvertGenerate = false)
public class QuestionCategoryBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 类型名称
     */
    @NotBlank(message = "类型名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    /**
     * 对话模式，precision_qa：精准问答模式，precision_de: 精准决策模式，summary_qa：总结问答模式
     */
    @NotBlank(message = "对话模式，precision_qa：精准问答模式，precision_de: 精准决策模式，summary_qa：总结问答模式不能为空", groups = { AddGroup.class, EditGroup.class })
    private String chatModel;

    /**
     * 提示词模版id
     */
    @NotNull(message = "提示词模版id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long promptId;

    /**
     * 应用id
     */
    @NotNull(message = "应用id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long appId;

    /**
     * 描述
     */
    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String descr;


}
