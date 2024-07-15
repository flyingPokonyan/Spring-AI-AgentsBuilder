package com.asiainfo.aiagent.app.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * chat model
 *
 * @author Angus
 * @date 2024/07/02
 */
@Getter
@AllArgsConstructor
public enum AppChatModel {

    NONE("none", "无"),

    /**
     * 一个问题对应一个文档
     */
    PRECISION_QA("precision_qa", "精准问答模式"),


    /**
     * 一个问题对应一个文档
     */
    PRECISION_DE("precision_de", "精准决策模式"),


    /**
     * 一个问题对饮多个文档
     */
    SUMMARY_QA("summary_qa", "总结模式");

    private String key;

    private String name;

    public static AppChatModel getByKey(String key) {
        for (AppChatModel model : AppChatModel.values()) {
            if (model.getKey().equals(key)) {
                return model;
            }
        }
        return null;
    }
}
