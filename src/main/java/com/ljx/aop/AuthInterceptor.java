package com.ljx.aop;

import com.ljx.annotation.AuthCheck;
import com.ljx.exception.BusinessException;
import com.ljx.exception.ErrorCode;
import com.ljx.model.entity.User;
import com.ljx.model.enums.UserRoleEnums;
import com.ljx.service.UserService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 描述: 鉴权拦截器
 *
 * @author LJX
 * @date 2021/01/05
 */
@Aspect
@Component
public class AuthInterceptor {

    @Resource
    private UserService userService;

    @Around("@annotation(authCheck)")
    public Object doInterceptor (ProceedingJoinPoint pjp, AuthCheck authCheck) throws Throwable {
        // 获取必须具备的用户权限
        String mustRole = authCheck.mustRole();
        //将角色权限字符串转换为枚举类型
        UserRoleEnums mustRoleEnum = UserRoleEnums.getEnumByValue(mustRole);

        //如果mustRoleEnum 为空，表示没有指定必须具备的角色权限，直接放行
        if (mustRoleEnum == null){
            return pjp.proceed();
        }

        //从全局请求上下文中获取当前请求
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        //获取当前登录用户
        User loginUser = userService.getLoginUser(request);

        // 获取当前登录用户的角色权限(会员权限、管理员权限等特殊权限)
        UserRoleEnums userRoleEnum = UserRoleEnums.getEnumByValue(loginUser.getUserRole());
        //如果用户角色权限为空，表示用户没有权限，抛出异常
        if (userRoleEnum == null){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        //  如果必须具备管理员权限，但当前登录用户不是管理员，则抛出异常
        if (UserRoleEnums.ADMIN.equals(mustRoleEnum)&& !UserRoleEnums.ADMIN.equals(userRoleEnum)){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 如果当前用户是管理员，放行执行原方法
        return pjp.proceed();


    }
}
