package com.agents.builder.main.domain;

import com.agents.builder.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.io.Serial;
import java.util.List;

/**
 * 对象 application_chat_record
 *
 * @author Angus
 * @date 2024-10-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("application_chat_record")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationChatRecord extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @TableId
    private Long id;

    /**
     *
     */
    private Integer voteStatus;

    /**
     *
     */
    private String problemText;

    /**
     *
     */
    private String answerText;

    /**
     *
     */
    private Long messageTokens;

    /**
     *
     */
    private Long answerTokens;

    /**
     *
     */
    private Long cost;

    /**
     *
     */
    private String details;

    /**
     *
     */
    private List<Long> improveParagraphIdList;

    /**
     *
     */
    private Double runTime;

    /**
     *
     */
    private Long recordIndex;

    /**
     *
     */
    private Long chatId;


}
