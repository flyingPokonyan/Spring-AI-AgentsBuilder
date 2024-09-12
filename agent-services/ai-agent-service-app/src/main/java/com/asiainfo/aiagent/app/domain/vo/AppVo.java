package com.asiainfo.aiagent.app.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.asiainfo.aiagent.app.domain.App;
import com.asiainfo.aiagent.app.domain.QuestionCategory;
import com.asiainfo.aiagent.app.domain.bo.QuestionCategoryBo;
import com.asiainfo.aiagent.app.workflow.LogicFlow;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;


/**
 * 应用视图对象 app_app
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = App.class)
public class AppVo extends BaseEntity implements Serializable {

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
     * logo地址
     */
    @ExcelProperty(value = "logo地址")
    private String logo;

    /**
     * 应用类型
     */
    private Integer type;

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
     * 问题优化
     */
    private Integer questionOptimize;

    /**
     * 默认提示词模版
     */
    @ExcelProperty(value = "默认提示词模版")
    private String defaultPrompt;

    /**
     * 问题联系人
     */
    private String contact;

    /**
     * 工作流版本
     */
    private String workflowVersion;


    private App.ModelSetting modelSetting;


    private App.KnowledgeStoreSetting knowledgeStoreSetting;

    /**
     * 知识库id列表
     */
    private List<Long> knowledgeIds;


    private List<QuestionCategory> questionCategories;

    private LogicFlow workFlow;


}
