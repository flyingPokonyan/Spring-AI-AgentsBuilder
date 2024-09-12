package com.asiainfo.aiagent.app.domain.bo;

import com.asiainfo.aiagent.app.domain.ChatRecords;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.Map;

/**
 * 对话记录业务对象 app_chat_records
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = ChatRecords.class, reverseConvertGenerate = false)
public class ChatRecordsBo extends BaseEntity {

    /**
     * id
     */
    @NotNull(message = "id不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 问题
     */
    @NotBlank(message = "问题不能为空", groups = { AddGroup.class })
    private String question;

    /**
     * 媒体内容如图片链接、语音链接
     */
    @NotBlank(message = "媒体内容如图片链接、语音链接不能为空", groups = { AddGroup.class })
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
    @NotBlank(message = "回话id不能为空", groups = { AddGroup.class})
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

    private List<Map<String, Object>> details;

}
