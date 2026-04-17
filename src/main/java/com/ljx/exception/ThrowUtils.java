package com.ljx.exception;

/**
 * 抛异常工具类
 */
public class ThrowUtils {
    public static void throwIf(Boolean condition, RuntimeException runtimeException){
        if(condition){
            throw runtimeException;
        }
    }

    public static void throwIf(Boolean condition,ErrorCode errorCode){
        throwIf(condition,new BusinessException(errorCode));
    }

    public static void throwIf(Boolean condition,ErrorCode errorCode,String message){
        throwIf(condition,new BusinessException(errorCode,message));

    }
}
