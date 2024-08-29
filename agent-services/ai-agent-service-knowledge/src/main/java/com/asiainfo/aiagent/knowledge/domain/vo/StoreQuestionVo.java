package com.asiainfo.aiagent.knowledge.domain.vo;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.knowledge.domain.StoreQuestion;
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
 * 问题视图对象 store_question
 *
 * @author Yang Chao
 * @date 2024-08-23
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = StoreQuestion.class)
public class StoreQuestionVo extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 内容
     */
    @ExcelProperty(value = "内容")
    private String content;

    /**
     * 命中次数
     */
    @ExcelProperty(value = "命中次数")
    private Integer hitNum;

    /**
     * 知识库id
     */
    @ExcelProperty(value = "知识库id")
    private Long knowledgeId;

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

    private Integer segmentCount;


}
