package com.asiainfo.aiagent.config;




import com.asiainfo.aiagent.common.R;
import com.asiainfo.aiagent.exception.BizException;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;


/**
 * 全局异常处理
 *
 * @author Angus
 * @date 2022/06/11
 **/
@Log4j2
@RestControllerAdvice
public class ControllerAdviceHandler {

    /**
     * 处理服务异常
     *
     * @param e 异常
     * @return 接口异常信息
     */
    @ExceptionHandler(value = BizException.class)
    public R<?> errorHandler(BizException e) {
        return R.fail(e.getCode(), e.getMessage());
    }



    /**
     * 处理参数校验异常
     *
     * @param e 异常
     * @return 接口异常信息
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<?> errorHandler(MethodArgumentNotValidException e) {
        return R.fail(500, Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage());
    }

    /**
     * 处理系统异常
     *
     * @param e 异常
     * @return 接口异常信息
     */
    @ExceptionHandler(value = Exception.class)
    public R<?> errorHandler(Exception e) {
        e.printStackTrace();
        return R.fail(500, Objects.requireNonNull(e.getMessage()));
    }

}
