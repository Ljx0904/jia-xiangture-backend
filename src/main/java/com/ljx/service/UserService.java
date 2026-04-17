package com.ljx.service;

import cn.hutool.http.server.HttpServerRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ljx.model.dto.*;
import com.ljx.model.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ljx.model.vo.UserLoginVO;
import com.ljx.model.vo.UserVO;
import org.springframework.http.HttpRequest;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
* @author JiaXiang
* @description 针对表【user(用户)】的数据库操作Service
* @createDate 2026-04-17 13:42:38
*/
public interface UserService extends IService<User> {

    /**
     * 用户注册
     * @param userRegisterDTO
     * @return
     */
    long userRegister(UserRegisterDTO userRegisterDTO);

    /**
     * 获取加密密码
     * @param password
     * @return
     */
    String  getEncryptPassword(String  password);

    /**
     * 用户登录
     * @param userLoginDTO
     * @return
     */
    UserLoginVO userLogin(UserLoginDTO userLoginDTO, HttpServletRequest request);

    /**
     * 脱敏登录用户信息
     * @param user
     * @return
     */
    UserLoginVO getUserLoginVO(User user);
    /**
     * 获取当前登录用户
     * @param request
     * @return
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 用户注销
     * @param request
     * @return
     */
    boolean userLogout(HttpServletRequest request);
    /**
     * 脱敏用户信息
     * @param user
     * @return
     */
    UserVO getUserVO(User user);

    /**
     * 脱敏用户信息集合
     * @param userList
     * @return
     */
    List<UserVO> getUserVOList(List<User> userList);

    /**
     * 获取分页查询条件
     * @param userQueryDTO
     * @return
     */
    QueryWrapper<User> getQueryWrapper(UserQueryDTO userQueryDTO);

    /**
     * 创建用户（仅管理员）
     * @param userAddDTO
     * @return
     */
    Long addUser(UserAddDTO userAddDTO);

    /**
     * 更新用户
     * @param userUpdateDTO
     * @return
     */
    boolean updateUser(UserUpdateDTO userUpdateDTO);

    /**
     * 分页查询用户数据（仅管理员）
     * @param userQueryDTO
     * @return
     */
    Page<UserVO> listUserVOByPage(UserQueryDTO userQueryDTO);
}
