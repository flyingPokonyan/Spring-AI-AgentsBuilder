package com.asiainfo.aiagent.knowledge.domain.bo;

import com.asiainfo.aiagent.knowledge.domain.StoreDoc;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.asiainfo.aiagent.knowledge.domain.StoreKnowledge;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * 知识库业务对象 store_knowledge
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = StoreKnowledge.class, reverseConvertGenerate = false)
public class StoreKnowledgeBo extends BaseEntity {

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
     * 描述
     */
    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String descr;

    /**
     * 类型
     */
    private String type;


    /**
     * qa: 问答对
     * text：普通文档
     */
    @NotBlank(message = "文档类型不能为空", groups = { AddGroup.class})
    private String docType;


    @NotNull(message = "文档不能为空", groups = { AddGroup.class })
    @NotEmpty(message = "文档不能为空", groups = { AddGroup.class })
    private List<StoreDocBo> documents;


}
