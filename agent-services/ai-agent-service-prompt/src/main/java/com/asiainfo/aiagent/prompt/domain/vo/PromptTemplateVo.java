package com.asiainfo.aiagent.prompt.domain.vo;

import com.asiainfo.aiagent.prompt.domain.PromptTemplate;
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
 * 提示词模版视图对象 prompt_template
 *
 * @author Yang Chao
 * @date 2024-07-01
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = PromptTemplate.class)
public class PromptTemplateVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 名称
     */
    @ExcelProperty(value = "名称")
    private String name;

    /**
     * 分类id
     */
    @ExcelProperty(value = "分类id")
    private String categoryId;

    /**
     * 内容
     */
    @ExcelProperty(value = "内容")
    private String content;

    /**
     * 参数列表 ,分隔
     */
    @ExcelProperty(value = "参数列表 ,分隔")
    private String paramList;

    /**
     * 描述
     */
    @ExcelProperty(value = "描述")
    private String descr;


}
