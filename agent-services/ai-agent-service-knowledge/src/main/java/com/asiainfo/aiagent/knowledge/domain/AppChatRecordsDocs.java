package com.asiainfo.aiagent.knowledge.domain;

import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 反馈关联文档对象 app_feedback_docs
 *
 * @author Yang Chao
 * @date 2024-07-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("app_chat_records_docs")
public class AppChatRecordsDocs extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 文档段落id
     */
    private Long segId;

    /**
     * 知识库id
     */
    private Long knowledgeId;

    /**
     * 文档id
     */
    private Long docId;

    /**
     * 对话
     */
    private Long chatId;

    /**
     * 相似度
     */
    private Double similarity;


}
