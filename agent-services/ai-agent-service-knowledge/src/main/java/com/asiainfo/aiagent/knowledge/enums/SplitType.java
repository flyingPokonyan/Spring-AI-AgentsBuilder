package com.asiainfo.aiagent.knowledge.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SplitType {

    SMART("smart","智能拆分","text"),

    DEFAULT_QA("qa","问答标准格式拆分","qa"),

    CUSTOMIZE("customize","自定义拆分","text");


    private String key;

    private String name;

    private String docType;



}
