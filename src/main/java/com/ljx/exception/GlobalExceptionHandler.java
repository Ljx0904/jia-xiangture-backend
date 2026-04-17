package com.ljx.exception;

import com.ljx.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = BusinessException.class)
    public Result businessExceptionHandler(BusinessException e){
        log.error("BusinessException异常信息",e);
        return Result.error(e.getCode(), e.getMessage());
    }
    @ExceptionHandler(value = RuntimeException.class)
    public Result businessExceptionHandler(RuntimeException e){
        log.error("RuntimeException异常信息:",e);
        return Result.error(ErrorCode.SYSTEM_ERROR, e.getMessage());
    }
}
