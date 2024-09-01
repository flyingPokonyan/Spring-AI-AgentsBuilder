package com.asiainfo.aiagent.app.workflow.compare.impl;

import com.asiainfo.aiagent.app.enums.CompareType;
import com.asiainfo.aiagent.app.workflow.compare.Compare;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class ContainCompareImpl extends Compare {
    @Override
    public CompareType type() {
        return CompareType.CONTAINS;
    }

    @Override
    public Boolean compare(Object source, Object target) {
        if (source instanceof String && target instanceof String){
            return ((String)target).contains((String)source);
        }
        if (source instanceof Collection && target instanceof Collection){
            return ((Collection)target).containsAll((Collection)source);
        }
        throw new ServiceException("类型错误");
    }
}
