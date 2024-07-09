package com.asiainfo.aiagent.app.domain.vo;

import com.asiainfo.aiagent.app.domain.AppFeedbackDocs;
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
 * 反馈关联文档视图对象 app_feedback_docs
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AppFeedbackDocs.class)
public class AppFeedbackDocsVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 文档段落id
     */
    @ExcelProperty(value = "文档段落id")
    private Long segId;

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
     * 反馈id
     */
    @ExcelProperty(value = "反馈id")
    private Long feedbackId;


}
