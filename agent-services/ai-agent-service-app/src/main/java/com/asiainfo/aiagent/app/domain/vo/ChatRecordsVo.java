package com.asiainfo.aiagent.app.domain.vo;

import com.asiainfo.aiagent.app.domain.ChatRecords;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreDocSegVo;
import com.asiainfo.aiagent.knowledge.domain.vo.StoreKnowledgeVo;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;


/**
 * 对话记录视图对象 app_chat_records
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ChatRecords.class)
public class ChatRecordsVo extends BaseEntity implements Serializable {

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
     * 媒体内容如图片链接、语音链接
     */
    @ExcelProperty(value = "媒体内容如图片链接、语音链接")
    private String medias;

    /**
     * 回答
     */
    private String answer;

    /**
     * 应用id
     */
    private Long appId;


    /**
     * 耗费时长
     */
    private Integer spendTime;

    /**
     * 回话id
     */
    @ExcelProperty(value = "回话id")
    private String sessionId;

    /**
     * 问题分类id
     */
    private Long qCategoryId;

    /**
     * 状态，-1：未解决，0：待解决/正常 1：已解决
     */
    private Integer status;

    /**
     * 是否有用，1：有用，-1：无用
     */
    private Integer useful;

    /**
     * 命中分类
     */
    private String qCategoryName;

    /**
     * 描述
     */
    private String descr;

    /**
     * 提示词
     */
    private String prompt;

    /**
     * 是否已经导入过文档，1：是，-1：否
     */
    private Integer imported;

    /**
     * 优化后的问题
     */
    private String optimizedQuestion;


    private List<StoreDocSegVo> hitDocs;

    private List<StoreKnowledgeVo> hitKnowledges;

    private String contact;

    private List<Map<String, Object>> details;


}
