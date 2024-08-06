package com.asiainfo.aiagent.common.core.flow;

import lombok.Data;

import java.util.Date;
import java.util.Map;

@Data
public class ProcessFlowContext {

    private Date startTime;


    private Map<String, Object> conditions;

}
