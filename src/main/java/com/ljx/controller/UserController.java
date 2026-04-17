package com.ljx.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ljx.annotation.AuthCheck;
import com.ljx.common.DeleteRequest;
import com.ljx.common.Result;
import com.ljx.constant.UserConstant;
import com.ljx.exception.ErrorCode;
import com.ljx.exception.ThrowUtils;
import com.ljx.model.dto.*;
import com.ljx.model.entity.User;
import com.ljx.model.enums.UserRoleEnums;
import com.ljx.model.vo.UserLoginVO;
import com.ljx.model.vo.UserVO;
import com.ljx.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 用户注册
     * @param userRegisterDTO
     * @return
     */
    @PostMapping("/register")
    public Result<Long> userRegister(@RequestBody UserRegisterDTO userRegisterDTO) {
        ThrowUtils.throwIf(userRegisterDTO == null, ErrorCode.PARAMS_ERROR);
        log.info("用户注册{}", userRegisterDTO);
        long userId = userService.userRegister(userRegisterDTO);
        return Result.success(userId);
    }

    /**
     * 用户登录
     * @param userLoginDTO
     * @return
     */
    @PostMapping("/login")
    public Result<UserLoginVO> userLogin(@RequestBody UserLoginDTO userLoginDTO, HttpServletRequest  request){
        ThrowUtils.throwIf(userLoginDTO == null, ErrorCode.PARAMS_ERROR);
        log.info("用户登录{}", userLoginDTO);
        UserLoginVO userLoginVO = userService.userLogin(userLoginDTO, request);
        return Result.success(userLoginVO);
    }

    /**
     * 获取当前登录用户
     * @param request
     * @return
     */
    @GetMapping("/get/login")
    public Result<UserLoginVO> getLoginUser(HttpServletRequest  request){
        log.info("获取当前登录用户");
        User user = userService.getLoginUser(request);
        return Result.success(userService.getUserLoginVO(user));
    }
    /**
     * 用户登出
     * @param request
     * @return
     */
    @PostMapping("/logout")
    public Result<Boolean> userLogout(HttpServletRequest request){
        log.info("用户登出");
        boolean result = userService.userLogout(request);
        return Result.success(result);
    }

    /**
     * 创建用户（仅管理员）
     * @param userAddDTO
     * @return
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public Result<Long> addUser(@RequestBody UserAddDTO userAddDTO){
        ThrowUtils.throwIf(userAddDTO == null, ErrorCode.PARAMS_ERROR);
        log.info("创建用户{}", userAddDTO);
        return Result.success(userService.addUser(userAddDTO));
    }
    /**
     * 根据id获取信息（仅管理员）
     * @param id
     * @return
     */
    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public Result<User> getUserById(Long id){
        ThrowUtils.throwIf(id == null, ErrorCode.PARAMS_ERROR);
        log.info("根据id获取信息{}",id);
        User user = userService.getById(id);
        ThrowUtils.throwIf(BeanUtil.isEmpty(user), ErrorCode.NOT_FOUND_ERROR);
        return Result.success(user);
    }

    /**
     * 删除用户（仅管理员）
     * @param deleteRequest
     * @return
     */
    @DeleteMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public Result<Boolean> deleteUser(@RequestBody DeleteRequest deleteRequest ){
        Long id = deleteRequest.getId();
        ThrowUtils.throwIf(id == null, ErrorCode.PARAMS_ERROR);
        log.info("删除用户{}",id);
        boolean remove = userService.removeById(id);
        ThrowUtils.throwIf(!remove, ErrorCode.OPERATION_ERROR);
        return Result.success(remove);
    }

    @GetMapping("/get/vo")
    public Result<UserVO> getUserVO(Long id) {
        ThrowUtils.throwIf(id == null, ErrorCode.PARAMS_ERROR);
        log.info("根据id获取信息{}",id);
        User user = userService.getById(id);
        ThrowUtils.throwIf(BeanUtil.isEmpty(user), ErrorCode.NOT_FOUND_ERROR);
        return Result.success(userService.getUserVO(user));
    }

    /**
     * 更新用户信息（仅管理员）
     * @param userUpdateDTO
     * @return
     */
    @PutMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public Result<Boolean> updateUser(@RequestBody UserUpdateDTO userUpdateDTO){
        ThrowUtils.throwIf(userUpdateDTO == null||userUpdateDTO.getId()==null, ErrorCode.PARAMS_ERROR);
        log.info("更新用户{}", userUpdateDTO);
        boolean result =userService.updateUser(userUpdateDTO);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return Result.success(result);

    }
    @PostMapping("/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public Result<Page<UserVO>> listUserVOByPage(UserQueryDTO userQueryDTO) {
        ThrowUtils.throwIf(userQueryDTO == null, ErrorCode.PARAMS_ERROR);
        log.info("分页获取用户列表{}", userQueryDTO);
        Page<UserVO> userVOPage=userService.listUserVOByPage(userQueryDTO);

        return Result.success(userVOPage);
    }



    



}
