package com.agents.builder.main.service;

/**
 * 通用 数据权限 服务
 *
 * @author Angus
 */
public interface IDataScopeService {

    /**
     * 获取角色自定义权限
     *
     * @param roleId 角色id
     * @return 部门id组
     */
    String getUserCustom(Long userId,String targetType,boolean isSelect);

}
