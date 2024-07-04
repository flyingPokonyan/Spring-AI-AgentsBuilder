package com.asiainfo.aiagent.app.domain.bo;

import com.asiainfo.aiagent.app.domain.ChatRecords;
import com.asiainfo.aiagent.common.mybatis.core.domain.BaseEntity;
import com.asiainfo.aiagent.common.core.validate.AddGroup;
import com.asiainfo.aiagent.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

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
     * 内容
     */
    @NotBlank(message = "内容不能为空", groups = { AddGroup.class, EditGroup.class })
    private String chatContent;

    /**
     * 媒体内容如图片链接、语音链接
     */
    @NotBlank(message = "媒体内容如图片链接、语音链接不能为空", groups = { AddGroup.class, EditGroup.class })
    private String medias;

    /**
     * 来源：user、system、ai
     */
    @NotBlank(message = "来源：user、system、ai不能为空", groups = { AddGroup.class, EditGroup.class })
    private String from;

    /**
     * 回话id
     */
    @NotBlank(message = "回话id不能为空", groups = { AddGroup.class, EditGroup.class })
    private String sessionId;


}
