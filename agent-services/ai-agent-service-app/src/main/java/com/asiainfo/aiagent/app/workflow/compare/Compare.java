package com.asiainfo.aiagent.app.workflow.compare;

import com.asiainfo.aiagent.app.enums.CompareType;

public abstract class Compare {

    public abstract CompareType type();


    public abstract Boolean compare(Object source, Object target);
}
