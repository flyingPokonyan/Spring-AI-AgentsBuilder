package com.asiainfo.aiagent.common.satoken.core.service;

import cn.dev33.satoken.stp.StpInterface;
import com.asiainfo.aiagent.common.core.domain.model.LoginUser;
import com.asiainfo.aiagent.common.core.enums.UserType;
import com.asiainfo.aiagent.common.satoken.utils.LoginHelper;
import org.apache.commons.compress.utils.Lists;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * sa-token 权限管理实现类
 *
 *
 */
public class SaPermissionImpl implements StpInterface {

    /**
     * 获取菜单权限列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        LoginUser loginUser = LoginHelper.getLoginUser();
        return new ArrayList<>(loginUser.getAllPermissions());
    }

    /**
     * 获取角色权限列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        LoginUser loginUser = LoginHelper.getLoginUser();

        return List.of(loginUser.getRoleKey());
    }
}
