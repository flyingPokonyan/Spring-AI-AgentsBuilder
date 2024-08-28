package com.asiainfo.aiagent.knowledge.domain.vo;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.knowledge.domain.StoreDoc;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * 知识库文档视图对象 store_doc
 *
 * @author Yang chao
 * @date 2024-06-25
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = StoreDoc.class)
public class StoreDocVo extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 标题
     */
    @ExcelProperty(value = "标题")
    private String title;

    /**
     * 文档状态
     */
    @ExcelProperty(value = "文档状态")
    private Integer status;

    /**
     * 启用状态，1：启用，0：禁用
     */
    @ExcelProperty(value = "启用状态，1：启用，0：禁用")
    private Integer enabled;

    /**
     * 命中处理方式，ai：模型优化，no：直接回答
     */
    @ExcelProperty(value = "命中处理方式，ai：模型优化，no：直接回答")
    private String dealMethod;

    /**
     * 描述
     */
    @ExcelProperty(value = "描述")
    private String descr;


    /**
     * 创建时间
     */
    private Date createTime;


    /**
     * 更新时间
     */
    private Date updateTime;

    private Long charCount;

    private Long segCount;

    private Long knowledgeId;

    private List<StoreDocSegVo> documents;


}
