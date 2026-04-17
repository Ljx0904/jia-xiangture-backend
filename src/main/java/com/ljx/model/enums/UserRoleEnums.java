package com.ljx.model.enums;


import cn.hutool.core.util.ObjectUtil;
import lombok.Getter;

/**
 * 用户角色枚举
 */
@Getter
public enum UserRoleEnums {
    USER ("用户","user"),
    ADMIN ("管理员","admin");

    private final String text;
    private final String value;

    UserRoleEnums(String text, String value) {
        this.text = text;
        this.value = value;
    }
    /**
     * 根据 value 获取对应的枚举实例
     *
     * @param value 要查找的枚举实例的 value
     * @return 匹配的枚举实例，如果未找到则返回 null
     */
    public static UserRoleEnums getEnumByValue(String value){
        // 使用 Hutool 工具类 ObjUtil 检查 value 是否为空
        if (ObjectUtil.isEmpty(value)){
            return null;
        }
        for (UserRoleEnums userRoleEnums : UserRoleEnums.values()) {
            // values() 方法是枚举类型提供的，用于获取枚举类中定义的所有枚举常量
            if (userRoleEnums.value.equals(value)){
                return userRoleEnums;
            }
        }
        return null;
    }
}
