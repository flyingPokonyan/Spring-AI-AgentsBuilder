package com.asiainfo.aiagent.components.config;

import jakarta.annotation.PostConstruct;
import org.python.core.PySystemState;
import org.python.util.PythonInterpreter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration
public class ScriptExecutorConfig {

    @Value("${script.python.jythonPath}")
    private String jythonPath;



    @PostConstruct
    public void init(){
        Properties props = new Properties();
        Properties preprops = System.getProperties();
        props.put("python.home", jythonPath);
        PythonInterpreter.initialize (preprops, props, new String[]{});
    }

    @Bean
    public PythonInterpreter getPythonInterpreter(){
        PySystemState systemState = new PySystemState();
        systemState.setdefaultencoding("UTF-8");
        return new PythonInterpreter(null, systemState);
    }



}
