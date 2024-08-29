package com.asiainfo.aiagent.knowledge.domain.bo;

import com.asiainfo.aiagent.knowledge.domain.StoreQuestion;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 问题业务对象 store_question
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = StoreQuestion.class, reverseConvertGenerate = false)
public class StoreQuestionBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 内容
     */
    @NotBlank(message = "内容不能为空", groups = { AddGroup.class, EditGroup.class })
    private String content;

    /**
     * 命中次数
     */
    private Integer hitNum;

    /**
     * 知识库id
     */
    @NotNull(message = "知识库id不能为空", groups = { AddGroup.class })
    private Long knowledgeId;


}
