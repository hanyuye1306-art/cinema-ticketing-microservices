package com.gouyan.system.domin.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 封装用户登录输入的信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SysUserVo implements Serializable {

    private static final long serialVersionUID = 1569995556375370096L;

    private String userName;
    private String password;
    //验证码
    private String checkCode;

}
