package com.asiainfo.aiagent.app.domain.vo;

import com.asiainfo.aiagent.app.domain.Workflow;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;


/**
 * 应用工作流视图对象 cmp_workflow
 *
 * @author Yang Chao
 * @date 2024-08-05
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Workflow.class)
public class WorkflowVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 应用id
     */
    @ExcelProperty(value = "应用id")
    private Long appId;

    /**
     * 工作流内容
     */
    @ExcelProperty(value = "工作流内容")
    private String logicFlow;



    /**
     * 链名称
     */
    @ExcelProperty(value = "链名称")
    private String chainId;


    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    @ExcelProperty(value = "描述")
    private String descr;

    /**
     * 版本号
     */
    private String version;


}
