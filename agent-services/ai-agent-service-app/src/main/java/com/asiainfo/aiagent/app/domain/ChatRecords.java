package com.asiainfo.aiagent.app.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 对话记录对象 app_chat_records
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("app_chat_records")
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
    private String chatContent;

    /**
     * 媒体内容如图片链接、语音链接
     */
    private String medias;

    /**
     * 来源：user、system、ai
     */
    private String from;

    /**
     * 回话id
     */
    private String sessionId;


}
