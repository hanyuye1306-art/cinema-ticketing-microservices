/*
 * 所在模块：gouyan-framework。 包：com.gouyan.framework.shiro。
 * 文件职责：承载 Jwt令牌 相关的类型和操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.framework.shiro;

import org.apache.shiro.authc.AuthenticationToken;

/**
 * 实现shiro的AuthenticationToken接口的类JwtToken
 */
// public 允许其他类访问。与 AuthenticationToken 建立接口关系，供调用方按约定使用。
public class JwtToken implements AuthenticationToken {

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = -4850522507718084699L;

    // token 保存令牌，String 文本，保留字符形式。在 getPrincipal、getCredentials 中使用。private 将访问限制在所属类内。
    private String token;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 token（令牌，String）。
    public JwtToken(String token){
        this.token = token;
    }

    // 访问Principal。返回 Object。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public Object getPrincipal() {
        return token;
    }

    // 访问Credentials。返回 Object。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public Object getCredentials() {
        return token;
    }
}
