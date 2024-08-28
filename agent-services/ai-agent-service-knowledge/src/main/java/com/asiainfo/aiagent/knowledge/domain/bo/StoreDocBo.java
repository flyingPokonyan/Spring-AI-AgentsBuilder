package com.asiainfo.aiagent.knowledge.domain.bo;

import com.asiainfo.aiagent.knowledge.domain.StoreDoc;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.*;
import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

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
    private String dealMethod;

    /**
     * 描述
     */
    private String descr;



    private List<StoreDocSegBo> documents;

    @NotNull(message = "知识库id不能为空", groups = { AddGroup.class })
    private Long knowledgeId;

    private Boolean segTitleAsQuestion = false;


    /**
     * qa: 问答对
     * text: 文本
     */
    private String type;

    private List<MultipartFile> file;

}
