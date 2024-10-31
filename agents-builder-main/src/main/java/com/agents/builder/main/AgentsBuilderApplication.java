package com.agents.builder.main;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;



@SpringBootApplication
@ComponentScan(basePackages = "com.agents.builder")
@MapperScan(basePackages = "com.agents.**.mapper")
public class AgentsBuilderApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentsBuilderApplication.class, args);
    }

}
