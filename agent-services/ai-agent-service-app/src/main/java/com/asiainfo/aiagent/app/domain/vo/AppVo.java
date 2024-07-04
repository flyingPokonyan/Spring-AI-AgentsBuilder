package com.asiainfo.aiagent.app.domain.vo;

import com.asiainfo.aiagent.app.domain.App;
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
 * 应用视图对象 app_app
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = App.class)
public class AppVo implements Serializable {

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
     * 描述
     */
    @ExcelProperty(value = "描述")
    private String descr;

    /**
     * 是否多轮对话，1：是：0否
     */
    @ExcelProperty(value = "是否多轮对话，1：是：0否")
    private Integer multipleWheels;

    /**
     * 开场白
     */
    @ExcelProperty(value = "开场白")
    private String prologue;

    /**
     * 问题优化，1：开启，0：关闭
     */
    @ExcelProperty(value = "问题优化，1：开启，0：关闭")
    private Integer questionOptimize;

    /**
     * 参数设置id
     */
    @ExcelProperty(value = "参数设置id")
    private Long paramId;

    /**
     * 应用类型
     */
    @ExcelProperty(value = "应用类型")
    private Long categoryId;


}
