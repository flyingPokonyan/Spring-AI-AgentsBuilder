package com.asiainfo.aiagent.app.domain.vo;

import com.asiainfo.aiagent.app.domain.QuestionCategory;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.asiainfo.aiagent.common.excel.annotation.ExcelDictFormat;
import com.asiainfo.aiagent.common.excel.convert.ExcelDictConvert;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;



/**
 * 问题类型视图对象 app_question_category
 *
 * @author Yang Chao
 * @date 2024-07-02
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = QuestionCategory.class)
public class QuestionCategoryVo extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 类型名称
     */
    @ExcelProperty(value = "类型名称")
    private String name;

    /**
     * 对话模式，precision_qa：精准问答模式，precision_de: 精准决策模式，summary_qa：总结问答模式
     */
    @ExcelProperty(value = "对话模式，precision_qa：精准问答模式，precision_de: 精准决策模式，summary_qa：总结问答模式")
    private String chatModel;


    /**
     * 提示词模版
     */
    @ExcelProperty(value = "提示词模版")
    private String prompt;


    /**
     * 应用id
     */
    @ExcelProperty(value = "应用id")
    private Long appId;

    /**
     * 描述
     */
    @ExcelProperty(value = "描述")
    private String descr;


}
