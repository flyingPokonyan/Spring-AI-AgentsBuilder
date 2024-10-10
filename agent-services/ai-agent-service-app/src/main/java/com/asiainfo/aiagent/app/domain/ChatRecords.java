package com.asiainfo.aiagent.app.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import lombok.*;

import java.io.Serial;
import java.util.List;
import java.util.Map;

/**
 * 对话记录对象 app_chat_records
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value="app_chat_records",autoResultMap = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRecords extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 内容
     */
    private String question;

    /**
     * 媒体内容如图片链接、语音链接
     */
    private String medias;

    /**
     * 回答
     */
    private String answer;


    /**
     * 耗费时长
     */
    private Integer spendTime;

    /**
     * 回话id
     */
    private String sessionId;

    /**
     * 问题分类id
     */
    private Long qCategoryId;

    /**
     * 应用id
     */
    private Long appId;

    /**
     * 状态，-1：未解决，0：待解决/正常 1：已解决
     */
    private Integer status;

    /**
     * 是否有用，1：有用，-1：无用
     */
    private Integer useful;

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

    @TableField(value = "details",
            typeHandler = FastjsonTypeHandler.class)
    private List<Map<String, Object>> details;

}
