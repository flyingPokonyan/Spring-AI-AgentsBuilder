package com.asiainfo.aiagent.knowledge.domain.bo;

import com.asiainfo.aiagent.knowledge.domain.StoreDoc;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.*;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * 知识库文档业务对象 store_doc
 *
 * @author Yang chao
 * @date 2024-06-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = StoreDoc.class, reverseConvertGenerate = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoreDocBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空", groups = { AddGroup.class, EditGroup.class })
    private String title;

    /**
     * 文档状态
     */
    private Integer status;

    /**
     * 启用状态，1：启用，0：禁用
     */
    private Integer enabled;

    /**
     * 命中处理方式，ai：模型优化，no：直接回答
     */
    @NotBlank(message = "命中处理方式，ai：模型优化，no：直接回答不能为空", groups = { AddGroup.class, EditGroup.class })
    private String dealMethod;

    /**
     * 描述
     */
    private String descr;


    @NotNull(message = "文本段不能为空", groups = { AddGroup.class })
    @NotEmpty(message = "文本段不能为空", groups = { AddGroup.class })
    private List<StoreDocSegBo> segList;


    private Long knowledgeId;


    /**
     * qa: 问答对
     * text: 文本
     */
    private String type;

}
