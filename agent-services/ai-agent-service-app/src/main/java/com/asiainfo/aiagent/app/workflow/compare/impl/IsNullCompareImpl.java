package com.asiainfo.aiagent.app.workflow.compare.impl;

import cn.hutool.core.util.ObjUtil;
import com.asiainfo.aiagent.app.enums.CompareType;
import com.asiainfo.aiagent.app.workflow.compare.Compare;
import org.springframework.stereotype.Service;

@Service
public class IsNullCompareImpl extends Compare {
    @Override
    public CompareType type() {
        return CompareType.NULL;
    }

    @Override
     public Boolean compare(Object source, Object target) {
        return ObjUtil.isNull(source);
    }
}
