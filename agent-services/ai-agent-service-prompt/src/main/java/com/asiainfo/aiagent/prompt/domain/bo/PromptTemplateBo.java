package com.asiainfo.aiagent.prompt.domain.bo;

import com.asiainfo.aiagent.prompt.domain.PromptTemplate;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 提示词模版业务对象 prompt_template
 *
 * @author Yang Chao
 * @date 2024-07-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = PromptTemplate.class, reverseConvertGenerate = false)
public class PromptTemplateBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 名称
     */
    @NotBlank(message = "名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    /**
     * 分类id
     */
    @NotBlank(message = "分类id不能为空", groups = { AddGroup.class, EditGroup.class })
    private String categoryId;

    /**
     * 内容
     */
    @NotBlank(message = "内容不能为空", groups = { AddGroup.class, EditGroup.class })
    private String content;

    /**
     * 参数列表 ,分隔
     */
    @NotBlank(message = "参数列表 ,分隔不能为空", groups = { AddGroup.class, EditGroup.class })
    private String paramList;

    /**
     * 描述
     */
    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String descr;


}
