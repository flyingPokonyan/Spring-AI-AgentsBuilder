package com.asiainfo.aiagent.app.domain.vo;

import com.asiainfo.aiagent.app.domain.Feedback;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.asiainfo.aiagent.common.excel.annotation.ExcelDictFormat;
import com.asiainfo.aiagent.common.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;



/**
 * 反馈视图对象 app_feedback
 *
 * @author Yang Chao
 * @date 2024-06-26
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Feedback.class)
public class FeedbackVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 问题
     */
    @ExcelProperty(value = "问题")
    private String question;

    /**
     * 回答
     */
    @ExcelProperty(value = "回答")
    private String answer;

    /**
     * 状态，0：待解决，1：已解决
     */
    @ExcelProperty(value = "状态，0：待解决，1：已解决")
    private Integer status;

    /**
     * 描述
     */
    @ExcelProperty(value = "描述")
    private String descr;

    /**
     * 应用id
     */
    @ExcelProperty(value = "应用id")
    private Long appId;

    /**
     * 类型
     */
    @ExcelProperty(value = "类型")
    private String type;

    /**
     * 文档id
     */
    @ExcelProperty(value = "文档id")
    private Long docId;

    private String segIds;


    private Long promptId;


}
