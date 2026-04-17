package com.ljx.model.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserLoginDTO implements Serializable {
    private static final long serialVersionUID = 6055996074332767695L;
    private String userAccount;
    private String userPassword;
}
