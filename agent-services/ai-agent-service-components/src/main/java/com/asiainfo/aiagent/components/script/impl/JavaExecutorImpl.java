package com.asiainfo.aiagent.components.script.impl;

import cn.hutool.core.util.ReUtil;
import cn.hutool.core.util.StrUtil;
import com.asiainfo.aiagent.components.enums.ScriptLanguage;
import com.asiainfo.aiagent.components.script.common.CommonScriptExecutor;
import org.codehaus.commons.compiler.CompilerFactoryFactory;
import org.codehaus.commons.compiler.IScriptEvaluator;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class JavaExecutorImpl  extends CommonScriptExecutor {
    @Override
    public ScriptLanguage type() {
        return ScriptLanguage.JAVA;
    }

    @Override
    public Object execute(String script, Map<String, Object> params) throws Exception {
        IScriptEvaluator se = (IScriptEvaluator) compile(script);
        return se.evaluate(new Object[]{params});
    }

    @Override
    public Object compile(String script) throws Exception {
        IScriptEvaluator se = CompilerFactoryFactory.getDefaultCompilerFactory(this.getClass().getClassLoader()).newScriptEvaluator();
        se.setTargetVersion(8);
        se.setReturnType(Object.class);
        se.setParameters(new String[] {"_meta"}, new Class[] {Map.class});
        se.cook(convertScript(script));
        return se;
    }



    private String convertScript(String script){
        //替换掉public，private，protected等修饰词
        String script1 = script.replaceAll("public class", "class")
                .replaceAll("private class", "class")
                .replaceAll("protected class", "class");

        //分析出class的具体名称
        String className = ReUtil.getGroup1("class\\s+(\\w+)\\s+implements", script1);

        if (StrUtil.isBlank(className)){
            throw new RuntimeException("cannot find class defined");
        }

        return "com.asiainfo.aiagent.components.script.body.JaninoCommonScriptBody;\n" +
                script1 + "\n" +
                StrUtil.format("{} item = new {}();\n", className, className) +
                "if (item instanceof JaninoCommonScriptBody){item.body(_meta);return null;}else{return item.body(_meta);}";
    }
}
