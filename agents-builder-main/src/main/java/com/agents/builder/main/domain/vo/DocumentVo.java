package com.agents.builder.main.domain.vo;

import com.agents.builder.main.domain.Document;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.agents.builder.common.excel.annotation.ExcelDictFormat;
import com.agents.builder.common.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;



/**
 * 视图对象 document
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Document.class)
public class DocumentVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long id;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String name;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long charLength;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String status;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Integer isActive;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String type;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String meta;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long datasetId;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String hitHandlingMethod;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long directlyReturnSimilarity;


}
