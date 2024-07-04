package com.asiainfo.aiagent.app.domain.vo;

import com.asiainfo.aiagent.app.domain.ChatRecords;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.asiainfo.aiagent.common.excel.annotation.ExcelDictFormat;
import com.asiainfo.aiagent.common.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;



/**
 * 对话记录视图对象 app_chat_records
 *
 * @author Yang Chao
 * @date 2024-07-04
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = ChatRecords.class)
public class ChatRecordsVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ExcelProperty(value = "id")
    private Long id;

    /**
     * 内容
     */
    @ExcelProperty(value = "内容")
    private String chatContent;

    /**
     * 媒体内容如图片链接、语音链接
     */
    @ExcelProperty(value = "媒体内容如图片链接、语音链接")
    private String medias;

    /**
     * 来源：user、system、ai
     */
    @ExcelProperty(value = "来源：user、system、ai")
    private String from;

    /**
     * 回话id
     */
    @ExcelProperty(value = "回话id")
    private String sessionId;


}
