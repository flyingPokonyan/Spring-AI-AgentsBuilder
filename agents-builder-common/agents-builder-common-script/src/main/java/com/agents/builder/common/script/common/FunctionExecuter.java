package com.agents.builder.common.script.common;

import java.util.Map;

public abstract class FunctionExecuter {

    public abstract Object execute(Map<String, Object> params) throws Exception;

    /**
     * init handler, invoked when JobThread init
     */
    public void init() throws Exception {
        // do something
    }


    /**
     * destroy handler, invoked when JobThread destroy
     */
    public void destroy() throws Exception {
        // do something
    }
}
