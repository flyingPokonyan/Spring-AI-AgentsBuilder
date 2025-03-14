package com.agents.builder.main.tools;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class SystemTools {


    @Bean("getDevice")
    @Description("根据ip获取设备信息")
    public Function<Request, String> getDevice() {
        return r->"思科设备";
    }



    public record Request(String ip) {}
}
