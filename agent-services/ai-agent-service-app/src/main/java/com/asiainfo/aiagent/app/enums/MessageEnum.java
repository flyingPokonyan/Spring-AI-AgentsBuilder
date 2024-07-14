package com.asiainfo.aiagent.app.enums;

import cn.hutool.core.lang.Assert;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.ai.chat.messages.MessageType;

@Getter
@AllArgsConstructor
public enum MessageEnum {

    AI("assistant", "AI"),

    USER("user", "用户"),

    FUNCTION("function", "函数"),

    SYSTEM("system", "系统");

    private String key;

    private String name;

    public static MessageEnum getByKey(String key) {
        for (MessageEnum messageEnum : MessageEnum.values()) {
            if (messageEnum.getKey().equals(key)) {
                return messageEnum;
            }
        }
        return null;
    }

    public static MessageType toSpringMessageType(String key) {
        MessageEnum messageEnum = getByKey(key);
        Assert.notNull(messageEnum, "message type is not exist");
        switch (messageEnum) {
            case AI:
                return MessageType.ASSISTANT;
            case USER:
                return MessageType.USER;
            case SYSTEM:
                return MessageType.SYSTEM;
            case FUNCTION:
                return MessageType.FUNCTION;
            default:
                return null;
        }
    }
}
