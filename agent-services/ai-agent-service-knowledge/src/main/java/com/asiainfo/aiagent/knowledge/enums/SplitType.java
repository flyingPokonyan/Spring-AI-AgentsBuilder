package com.asiainfo.aiagent.knowledge.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SplitType {

    SMART("smart","智能拆分"),

    DEFAULT("default","默认标准格式拆分"),

    CUSTOMIZE("customize","自定义拆分");


    private String key;

    private String name;



}
