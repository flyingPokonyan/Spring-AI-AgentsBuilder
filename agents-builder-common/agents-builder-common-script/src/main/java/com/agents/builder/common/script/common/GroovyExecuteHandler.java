package com.agents.builder.common.script.common;


import com.agents.builder.common.script.common.FunctionExecuter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class GroovyExecuteHandler extends FunctionExecuter {

	private final FunctionExecuter functionExecuter;

	@Override
	public Object execute(Map<String, Object> params) throws Exception {
		log.info("GroovyExecuteHandler execute ==== params: {}",params);
		return functionExecuter.execute(params);
	}

	@Override
	public void init() throws Exception {
		this.functionExecuter.init();
	}

	@Override
	public void destroy() throws Exception {
		this.functionExecuter.destroy();
	}
}
