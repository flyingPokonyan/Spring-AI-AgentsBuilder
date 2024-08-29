package com.asiainfo.aiagent.knowledge.domain.bo;

import com.asiainfo.aiagent.common.web.enums.BusinessType;
import com.asiainfo.aiagent.knowledge.domain.StoreSegQuestion;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.*;
import jakarta.validation.constraints.*;

/**
 * 分段问题关联业务对象 store_seg_question
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@AutoMapper(target = StoreSegQuestion.class, reverseConvertGenerate = false)
public class StoreSegQuestionBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 知识库id
     */
    private Long knowledgeId;

    /**
     * 文档id
     */
    private Long docId;

    /**
     * 分段id
     */
    @NotNull(message = "分段id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long segId;

    /**
     * 问题id
     */
    private Long questionId;


    private String question;


    private BusinessType optType;

}
