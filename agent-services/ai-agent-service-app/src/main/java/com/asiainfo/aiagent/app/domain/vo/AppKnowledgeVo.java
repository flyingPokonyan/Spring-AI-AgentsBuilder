package com.asiainfo.aiagent.app.domain.vo;

import com.asiainfo.aiagent.app.domain.AppKnowledge;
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
 * 应用知识库关联视图对象 app_app_knowledge
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AppKnowledge.class)
public class AppKnowledgeVo extends BaseEntity implements Serializable {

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
     * 知识库id
     */
    @ExcelProperty(value = "知识库id")
    private Long knowledgeId;


}
