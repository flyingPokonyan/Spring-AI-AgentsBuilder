package com.asiainfo.aiagent.app.workflow.compare.impl;

import com.asiainfo.aiagent.app.enums.CompareType;
import com.asiainfo.aiagent.app.workflow.compare.Compare;
import com.asiainfo.aiagent.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class LenGeCompareImpl extends Compare {
    @Override
    public CompareType type() {
        return CompareType.LEN_GREATER_THAN_OR_EQUAL;
    }

    @Override
     public Boolean compare(Object source, Object target) {
        if (source instanceof Collection && target instanceof Integer){
            return ((Collection) source).size() >= ((Integer) target);
        }
        if (source instanceof Collection && target instanceof String){
            return ((Collection) source).size() >= Integer.parseInt((String) target);
        }
        if (source instanceof String && target instanceof Integer){
            return ((String) source).length() >= ((Integer) target);
        }
        throw new ServiceException("类型错误");
    }
}
