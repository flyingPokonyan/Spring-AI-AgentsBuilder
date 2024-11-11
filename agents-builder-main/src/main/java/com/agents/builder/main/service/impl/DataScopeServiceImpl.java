package com.agents.builder.main.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import com.agents.builder.common.core.enums.OperateTargetType;
import com.agents.builder.common.core.enums.OperateType;
import com.agents.builder.common.core.utils.StreamUtils;
import com.agents.builder.main.domain.TeamMemberPermission;
import com.agents.builder.main.mapper.TeamMemberPermissionMapper;
import com.agents.builder.main.service.IDataScopeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 数据权限 实现
 * <p>
 * 注意: 此Service内不允许调用标注`数据权限`注解的方法
 * 例如: deptMapper.selectList 此 selectList 方法标注了`数据权限`注解 会出现循环解析的问题
 *
 * @author Angus
 */
@RequiredArgsConstructor
@Service("sdss")
public class DataScopeServiceImpl implements IDataScopeService {

    private final TeamMemberPermissionMapper permissionMapper;

    private final static Set<String> MAIN = Set.of(OperateTargetType.APP.getKey(),OperateTargetType.DATASET.getKey());

    private final static Set<String> BASE = Set.of(OperateTargetType.MODEL.getKey(),OperateTargetType.FUNCTION_LIB.getKey());


    @Override
    public String getUserCustom(Long userId,String targetType,boolean isSelect) {
        List<TeamMemberPermission> permissions = null;
        if (MAIN.contains(targetType)) {
            permissions = permissionMapper.getUserMainTargetPermission(userId,targetType)
                    .stream().filter(item->(item.getOperate()!=null&&item.getOperate().get(OperateType.USE.getKey())&&isSelect)
                    || (item.getOperate()!=null&&item.getOperate().get(OperateType.MANAGE.getKey())&&!isSelect))
                    .collect(Collectors.toList());
        }

        if (BASE.contains(targetType)){
            permissions = permissionMapper.getUserBaseTargetPermission(userId,targetType)
                    .stream().collect(Collectors.toList());
        }

        if (CollUtil.isNotEmpty(permissions)) {
            return StreamUtils.join(permissions, rd -> Convert.toStr(rd.getId()));
        }
        return null;
    }
}
