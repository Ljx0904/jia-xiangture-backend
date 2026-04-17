package com.ljx.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ljx.constant.UserConstant;
import com.ljx.exception.BusinessException;
import com.ljx.exception.ErrorCode;
import com.ljx.exception.ThrowUtils;
import com.ljx.model.dto.*;
import com.ljx.model.entity.User;
import com.ljx.model.enums.UserRoleEnums;
import com.ljx.model.vo.UserLoginVO;
import com.ljx.model.vo.UserVO;
import com.ljx.service.UserService;
import com.ljx.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author JiaXiang
* @description 针对表【user(用户)】的数据库操作Service实现
* @createDate 2026-04-17 13:42:38
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService{

    @Override
    public long userRegister(UserRegisterDTO userRegisterDTO) {
        String userAccount = userRegisterDTO.getUserAccount();
        String userPassword = userRegisterDTO.getUserPassword();
        String checkPassword = userRegisterDTO.getCheckPassword();
        //1.校验数据
        if (BeanUtil.isEmpty(userRegisterDTO)|| StrUtil.hasBlank(userAccount, userPassword, checkPassword)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"参数错误");
        }
        if (userAccount.length() < 4){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户账户过短");
        }
        if (userPassword.length() < 8 || checkPassword.length() < 8){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户密码过短");
        }
        //2.判断密码是否一致
        if (!userPassword.equals(checkPassword)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"两次输入密码不一致");
        }
        //3.判断账户不能重复
        QueryWrapper<User> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("userAccount",userAccount);
        Long count = this.baseMapper.selectCount(queryWrapper);
        ThrowUtils.throwIf(count>0,ErrorCode.PARAMS_ERROR,"该用户账户已经注册过了");
        //4.加密
        String encryptPassword = getEncryptPassword(userPassword);
        //5.插入数据到数据库
        //封装
        User user=new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(encryptPassword);
        user.setUserName("无名");
        user.setUserRole(UserRoleEnums.USER.getValue());

        boolean saveResult = this.save(user);
        if (!saveResult){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"注册失败");
        }

        return user.getId();
    }



    /**
     * 用户登录
     * @param userLoginDTO
     * @return
     */
    @Override
    public UserLoginVO userLogin(UserLoginDTO userLoginDTO, HttpServletRequest  request) {
        String userAccount = userLoginDTO.getUserAccount();
        String userPassword = userLoginDTO.getUserPassword();
        //1.校验数据
        if (BeanUtil.isEmpty(userLoginDTO)|| StrUtil.hasBlank(userAccount, userPassword)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"参数错误");
        }
        if (userAccount.length() < 4){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户账户过短");
        }
        if (userPassword.length() < 8){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户密码过短");
        }
        //2.查询用户
        QueryWrapper<User> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("userAccount",userAccount);
        queryWrapper.eq("userPassword",getEncryptPassword(userPassword));
        User user = this.baseMapper.selectOne(queryWrapper);
        if (BeanUtil.isEmpty( user)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户不存在或密码错误");
        }
        request.getSession().setAttribute(UserConstant.USER_LOGIN_STATE,user);
        return getUserLoginVO( user);
    }
    /**
     * 获取加密密码
     * @param password
     * @return
     */
    @Override
    public String getEncryptPassword(String password) {
        //混淆密码
        final String SALT = "ljx";
        return DigestUtils.md5DigestAsHex((SALT+password).getBytes());
    }

    /**
     * 脱敏用户信息
     * @param user
     * @return
     */
    @Override
    public UserLoginVO getUserLoginVO(User user) {
        if (BeanUtil.isEmpty(user)){
            return null;
        }
        UserLoginVO userLoginVO = new UserLoginVO();
        BeanUtil.copyProperties(user ,userLoginVO);
        return userLoginVO;
    }

    /**
     * 获取当前登录用户
     * @param request
     * @return
     */
    @Override
    public User getLoginUser(HttpServletRequest request) {
        //判断是否已经登录
        User user = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if (BeanUtil.isEmpty(user)||user.getId()==null){
            //未登录,抛出异常
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        //从数据库查询最新数据，如果追求性能, 直接返回 user 对象(利用缓存, 不推荐)
        Long userId = user.getId();
        //查询
        user = getById(userId);
        //再次校验，确保用户数据没有被删除
        if (BeanUtil.isEmpty(user)){
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }

        return user;
    }

    @Override
    public boolean userLogout(HttpServletRequest request) {
        //判断是否已经登录
        User user = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if (BeanUtil.isEmpty(user)||user.getId()==null){
            //未登录,抛出异常
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);

        }
        request.getSession().removeAttribute(UserConstant.USER_LOGIN_STATE);

        return true;
    }

    @Override
    public UserVO getUserVO(User user) {
        if (BeanUtil.isEmpty(user)){
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtil.copyProperties(user,userVO);
        return userVO;

    }

    /**
     * 获取脱敏后的用户列表方法
     * @param userList
     * @return
     */
    @Override
    public List<UserVO> getUserVOList(List<User> userList) {
        if (CollectionUtil.isEmpty(userList)){
            return new ArrayList<>();
        }
        return userList.stream().map(
                this::getUserVO
        ).collect(Collectors.toList());

    }

    /**
     * 获取查询条件
     * @param userQueryDTO
     * @return
     */
    @Override
    public QueryWrapper<User> getQueryWrapper(UserQueryDTO userQueryDTO) {
        if (BeanUtil.isEmpty(userQueryDTO)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"请求参数错为空");
        }
        Long id = userQueryDTO.getId();
        String userName = userQueryDTO.getUserName();
        String userAccount = userQueryDTO.getUserAccount();
        String userProfile = userQueryDTO.getUserProfile();
        String userRole = userQueryDTO.getUserRole();
        String sortField = userQueryDTO.getSortField();
        String sortOrder = userQueryDTO.getSortOrder();

        QueryWrapper<User> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotEmpty(id),"id", id);
        queryWrapper.like(StrUtil.isNotEmpty(userAccount),"userAccount", userAccount);
        queryWrapper.like(StrUtil.isNotEmpty(userName),"userName", userName);
        queryWrapper.like(StrUtil.isNotEmpty(userProfile),"userProfile", userProfile);
        queryWrapper.eq(StrUtil.isNotEmpty(userRole),"userRole", userRole);
        // 利用排序, 如果传入参数中, 获取到的排序规则参数不为空, 就按照升序排序 ascend 排序查找到的数据, 降序规则: descend
        queryWrapper.orderBy(StrUtil.isNotEmpty(sortField),sortOrder.equals("ascend"),sortField);
        return queryWrapper;
    }

    /**
     * 添加用户(管理员)
     * @param userAddDTO
     * @return
     */
    @Override
    public Long addUser(UserAddDTO userAddDTO) {
        User user = new User();
        BeanUtil.copyProperties(userAddDTO,user);
        final String DEFAULT_PASSWORD = "12345678";
        user.setUserPassword(getEncryptPassword(DEFAULT_PASSWORD));
        boolean result = save(user);
        if (!result){
            throw new BusinessException(ErrorCode.OPERATION_ERROR);
        }
        return user.getId();
    }

    @Override
    public boolean updateUser(UserUpdateDTO userUpdateDTO) {
        User user = new User();
        BeanUtil.copyProperties(userUpdateDTO,user);
        return updateById(user);
    }

    @Override
    public Page<UserVO> listUserVOByPage(UserQueryDTO userQueryDTO) {
        long current = userQueryDTO.getCurrent();
        long size = userQueryDTO.getPageSize();
        Page<User> page = new Page<>(current, size);
        QueryWrapper<User> queryWrapper = this.getQueryWrapper(userQueryDTO);
        Page<User> userPage = this.page(page, queryWrapper);
        Page<UserVO> userVOPage = new Page<>(current,size, userPage.getTotal());
        userVOPage.setRecords(this.getUserVOList(userPage.getRecords()));
        return userVOPage;
    }
}




