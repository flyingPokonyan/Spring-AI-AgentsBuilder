package com.agents.builder.main.domain.vo;

import com.agents.builder.main.domain.ApplicationApiKey;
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
 * 视图对象 application_api_key
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ApplicationApiKey.class)
public class ApplicationApiKeyVo implements Serializable {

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
    private String secretKey;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Integer isActive;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long applicationId;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long userId;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Integer allowCrossDomain;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String crossDomainList;


}
