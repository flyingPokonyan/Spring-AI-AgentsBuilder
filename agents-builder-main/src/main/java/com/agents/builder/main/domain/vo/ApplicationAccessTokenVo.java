package com.agents.builder.main.domain.vo;

import com.agents.builder.main.domain.ApplicationAccessToken;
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
 * 视图对象 application_access_token
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ApplicationAccessToken.class)
public class ApplicationAccessTokenVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long applicationId;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String accessToken;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Integer isActive;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long accessNum;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Integer whiteActive;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String whiteList;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Integer showSource;


}
