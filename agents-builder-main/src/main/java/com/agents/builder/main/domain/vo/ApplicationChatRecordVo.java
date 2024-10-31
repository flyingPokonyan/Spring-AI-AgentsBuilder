package com.agents.builder.main.domain.vo;

import com.agents.builder.main.domain.ApplicationChatRecord;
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
 * 视图对象 application_chat_record
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ApplicationChatRecord.class)
public class ApplicationChatRecordVo implements Serializable {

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
    private String voteStatus;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String problemText;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String answerText;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long messageTokens;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long answerTokens;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long const;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String details;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private String improveParagraphIdList;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long runTime;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long index;

    /**
     * 
     */
    @ExcelProperty(value = "")
    private Long chatId;


}
