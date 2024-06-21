package com.asiainfo.aiagent.main.exception;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author： Angus
 * @Date：  17:30
 * @Description：自定义异常类
 */
@Getter
@AllArgsConstructor
public class BizException extends RuntimeException{
    /**
     * 错误码
     */
    private Integer code = 500;

    /**
     * 错误信息
     */
    private final String message;

    public BizException(String message){
        this.message = message;
    }
}
