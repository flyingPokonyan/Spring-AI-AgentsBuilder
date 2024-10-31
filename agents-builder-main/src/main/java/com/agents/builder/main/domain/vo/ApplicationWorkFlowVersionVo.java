package com.agents.builder.main.domain.vo;

import com.agents.builder.main.domain.ApplicationWorkFlowVersion;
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
 * 视图对象 application_work_flow_version
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ApplicationWorkFlowVersion.class)
public class ApplicationWorkFlowVersionVo implements Serializable {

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
    private String workFlow;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long applicationId;


}
