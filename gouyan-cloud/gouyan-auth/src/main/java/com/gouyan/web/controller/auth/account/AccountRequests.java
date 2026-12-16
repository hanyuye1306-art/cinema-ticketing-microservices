/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth.account。
 * 文件职责：数据传输对象，集中描述某类请求或响应的字段。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.auth.account;

import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.*;

/** Public account APIs deliberately do not accept IDs, roles or password hashes. */
// public 允许其他类访问，final 禁止继承该类。
public final class AccountRequests {
    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。
    private AccountRequests() { }

    // Lombok 生成读取字段的方法；移除后外部无法通过这些生成的方法取值。
    // @Setter。Lombok 生成写入字段的方法；移除后调用方或框架无法通过这些生成的方法赋值。
    @Getter @Setter
    // public 允许其他类访问，static 表示由类持有或调用。承载 Identity 相关的类型和操作。
    public static class Identity {
        // userName 保存用户名称，String 文本，保留字符形式。private 将访问限制在所属类内。
        // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
        @NotBlank(message = "请输入用户名")
        // 限制字符串长度或集合元素数；移除后这项上下界检查失效。
        @Size(min = 2, max = 20, message = "用户名长度为2到20个字符")
        private String userName;
        // email 保存邮箱，String 文本，保留字符形式。private 将访问限制在所属类内。
        // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
        @NotBlank(message = "请输入注册时绑定的邮箱")
        // 校验非空值的邮箱格式；移除后此处不检查邮箱格式。
        @Email(message = "邮箱格式不正确")
        // 限制字符串长度或集合元素数；移除后这项上下界检查失效。
        @Size(max = 254, message = "邮箱地址过长")
        private String email;
    }

    // Lombok 生成读取字段的方法；移除后外部无法通过这些生成的方法取值。
    // @Setter。Lombok 生成写入字段的方法；移除后调用方或框架无法通过这些生成的方法赋值。
    @Getter @Setter
    // public 允许其他类访问，static 表示由类持有或调用。继承 Identity，可复用父类成员。
    public static class Register extends Identity {
        // password 保存密码，String 文本，保留字符形式。private 将访问限制在所属类内。
        // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
        @NotBlank(message = "请输入密码")
        // 限制字符串长度或集合元素数；移除后这项上下界检查失效。
        @Size(min = 6, max = 16, message = "密码长度为6到16个字符")
        private String password;
        // confirmPassword 保存确认密码，String 文本，保留字符形式。private 将访问限制在所属类内。
        // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
        @NotBlank(message = "请确认密码")
        private String confirmPassword;
        // captchaVerification 保存图形验证码凭证，String 文本，保留字符形式。private 将访问限制在所属类内。
        // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
        @NotBlank(message = "请完成图形验证码")
        // 限制字符串长度或集合元素数；移除后这项上下界检查失效。
        @Size(max = 2048)
        private String captchaVerification;
        // sex 保存性别，Boolean 对象，可区分真、假和未提供。private 将访问限制在所属类内。
        // 要求引用有值；移除后 null 不再被这条约束拒绝。
        @NotNull(message = "请选择性别")
        private Boolean sex;
    }

    // Lombok 生成读取字段的方法；移除后外部无法通过这些生成的方法取值。
    // @Setter。Lombok 生成写入字段的方法；移除后调用方或框架无法通过这些生成的方法赋值。
    @Getter @Setter
    // public 允许其他类访问，static 表示由类持有或调用。继承 Identity，可复用父类成员。
    public static class SendCode extends Identity {
        // captchaVerification 保存图形验证码凭证，String 文本，保留字符形式。private 将访问限制在所属类内。
        // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
        @NotBlank(message = "请完成图形验证码")
        // 限制字符串长度或集合元素数；移除后这项上下界检查失效。
        @Size(max = 2048)
        private String captchaVerification;
    }

    // Lombok 生成读取字段的方法；移除后外部无法通过这些生成的方法取值。
    // @Setter。Lombok 生成写入字段的方法；移除后调用方或框架无法通过这些生成的方法赋值。
    @Getter @Setter
    // public 允许其他类访问，static 表示由类持有或调用。继承 Identity，可复用父类成员。
    public static class Reset extends Identity {
        // code 保存验证码，String 文本，保留字符形式。private 将访问限制在所属类内。
        // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
        @NotBlank(message = "请输入邮箱验证码")
        // 用正则表达式检查非空字符串的格式；移除后此模式不再约束输入。
        @Pattern(regexp = "[0-9]{6}", message = "邮箱验证码为6位数字")
        private String code;
        // password 保存密码，String 文本，保留字符形式。private 将访问限制在所属类内。
        // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
        @NotBlank(message = "请输入新密码")
        // 限制字符串长度或集合元素数；移除后这项上下界检查失效。
        @Size(min = 6, max = 16, message = "密码长度为6到16个字符")
        private String password;
        // confirmPassword 保存确认密码，String 文本，保留字符形式。private 将访问限制在所属类内。
        // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
        @NotBlank(message = "请确认新密码")
        private String confirmPassword;
    }
}
