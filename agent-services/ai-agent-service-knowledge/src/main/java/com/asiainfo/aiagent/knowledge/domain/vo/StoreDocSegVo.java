package com.asiainfo.aiagent.knowledge.domain.vo;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.knowledge.domain.StoreDocSeg;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.asiainfo.aiagent.common.excel.annotation.ExcelDictFormat;
import com.asiainfo.aiagent.common.excel.convert.ExcelDictConvert;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;



/**
 * 文档片段视图对象 store_doc_seg
 *
 * @author Yang chao
 * @date 2024-06-25
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = StoreDocSeg.class)
public class StoreDocSegVo extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;


    /**
     * block id
     */
    private String blockId;

    /**
     * 标题
     */
    @ExcelProperty(value = "标题")
    private String title;

    /**
     * 字符数
     */
    @ExcelProperty(value = "字符数")
    private Long charCount;

    /**
     * 内容
     */
    @ExcelProperty(value = "内容")
    private String content;

    /**
     * 文档id
     */
    private Long docId;

    @ExcelProperty(value = "文档")
    private String docName;

    private String knowledgeName;


    /**
     * 是否启用
     */
    @ExcelProperty(value = "是否启用")
    private Integer enabled;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * qa: 问答对
     * text：普通文本
     */
    private String docType;

    private Long knowledgeId;

    /**
     * 创建时间
     */
    private Date createTime;


    /**
     * 更新时间
     */
    private Date updateTime;
}
