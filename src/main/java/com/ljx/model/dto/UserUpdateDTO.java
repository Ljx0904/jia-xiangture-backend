package com.ljx.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 管理员修改用户
 */

@Data
public class UserUpdateDTO implements Serializable {


    /**
     * id
     */
    private Long id;
    /**
     * 账号
     */
    private String userAccount;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 用户简介
     */
    private String userProfile;

    /**
     * 用户角色：user/admin
     */
    private String userRole;

    

    private static final long serialVersionUID = 1L;
}
