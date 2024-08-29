package com.asiainfo.aiagent.knowledge.domain.vo;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.knowledge.domain.StoreSegQuestion;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.asiainfo.aiagent.common.core.excel.annotation.ExcelDictFormat;
import com.asiainfo.aiagent.common.core.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;



/**
 * 分段问题关联视图对象 store_seg_question
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = StoreSegQuestion.class)
public class StoreSegQuestionVo extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 知识库id
     */
    @ExcelProperty(value = "知识库id")
    private Long knowledgeId;

    /**
     * 文档id
     */
    @ExcelProperty(value = "文档id")
    private Long docId;

    /**
     * 分段id
     */
    @ExcelProperty(value = "分段id")
    private Long segId;

    /**
     * 问题id
     */
    @ExcelProperty(value = "问题id")
    private Long questionId;

    private String question;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人")
    private Long createBy;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;


}
