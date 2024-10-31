package com.agents.builder.main.domain.vo;

import com.agents.builder.main.domain.Paragraph;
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
 * 视图对象 paragraph
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Paragraph.class)
public class ParagraphVo implements Serializable {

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
    private String content;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String title;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String status;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long hitNum;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Integer isActive;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long datasetId;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long documentId;


}
