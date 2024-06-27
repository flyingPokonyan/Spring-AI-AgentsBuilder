package com.asiainfo.aiagent.app.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;


@Data
//@Document(indexName = "alarm-keywords",createIndex = true)
public class AlarmKeywords {
//    @Id
//    @Field(type = Text)
    private String id;
//    @Field(type = Text)
    @ExcelProperty(value = "告警厂商")
    private String vendor;
//    @Field(type = Text)
    @ExcelProperty(value = "告警类型")
    private String type;
//    @Field(type = Text)
    @ExcelProperty(value = "告警规则")
    private String rule;
//    @Field(type = FieldType.Integer)
    @ExcelProperty(value = "告警级别")
    private String level;
//    @Field(type = Text)
    @ExcelProperty(value = "告警状态")
    private String status;
//    @Field(type = Text,analyzer="ik_max_word")
    @ExcelProperty(value = "告警匹配关键字")
    private String keywords;
}
