package com.agents.builder.main.domain.vo;

import com.agents.builder.main.domain.ProblemParagraphMapping;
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
 * 视图对象 problem_paragraph_mapping
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ProblemParagraphMapping.class)
public class ProblemParagraphMappingVo implements Serializable {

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
    private Long datasetId;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long documentId;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long paragraphId;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long problemId;


}
