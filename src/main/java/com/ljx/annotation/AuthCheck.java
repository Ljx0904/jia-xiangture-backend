package com.ljx.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 权限校验
 *
 * @author ljx
 */
@Target(ElementType.METHOD)          // 注解的生效范围: 定义为方法注解
@Retention(RetentionPolicy.RUNTIME)  // 注解的生效时机: 运行时生效
public @interface AuthCheck {
    /*
        mustRole() 一个字符串类型的元素，用于指定必须拥有的角色。
        如果该元素不指定值（即默认值），则默认为空字符串 ""
    * */
    String mustRole() default "";
}
