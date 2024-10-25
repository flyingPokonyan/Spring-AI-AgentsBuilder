package com.asiainfo.aiagent.common.core.translation.core.impl;

import lombok.AllArgsConstructor;
import com.asiainfo.aiagent.common.core.service.UserService;
import com.asiainfo.aiagent.common.core.translation.annotation.TranslationType;
import com.asiainfo.aiagent.common.core.translation.constant.TransConstant;
import com.asiainfo.aiagent.common.core.translation.core.TranslationInterface;

/**
 * 用户名翻译实现
 *
 * @author Yang Chao
 */
@AllArgsConstructor
@TranslationType(type = TransConstant.USER_ID_TO_NAME)
public class UserNameTranslationImpl implements TranslationInterface<String> {

    private final UserService userService;

    @Override
    public String translation(Object key, String other) {
        if (key instanceof Long id) {
            return userService.selectUserNameById(id);
        }
        return null;
    }
}
