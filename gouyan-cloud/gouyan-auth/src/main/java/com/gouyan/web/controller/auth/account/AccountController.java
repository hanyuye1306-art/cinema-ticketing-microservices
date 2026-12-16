/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth.account。
 * 文件职责：HTTP 请求入口，负责接收参数、调用下层并形成响应。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.auth.account;

import com.gouyan.common.response.ResponseResult;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// 给控制器或方法声明 HTTP 路径等匹配条件；类上的路径与方法路径组合，移除会改变路由匹配。
@RequestMapping("/sysUser")
// public 允许其他类访问。
public class AccountController {
    // accounts 保存accounts，AccountService 类型。在 register、sendCode、reset 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final AccountService accounts;
    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 accounts（accounts，AccountService）。
    public AccountController(AccountService accounts) { this.accounts = accounts; }

    // 注册账号。方法中调用 accounts.register、http.getRemoteAddr。参数 request（请求，AccountRequests.Register），http（http，HttpServletRequest）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 request 上的 @Valid。触发 Bean Validation 对对象字段约束的检查；移除后该入口不再通过此注解递归校验。
    // 参数 request 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/register")
    public ResponseResult register(@Valid @RequestBody AccountRequests.Register request, HttpServletRequest http) {
        accounts.register(request, http.getRemoteAddr());
        return ResponseResult.success("注册成功，请登录");
    }

    // 发送找回密码验证码。方法中调用 accounts.sendCode、http.getRemoteAddr。参数 request（请求，AccountRequests.SendCode），http（http，HttpServletRequest）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 request 上的 @Valid。触发 Bean Validation 对对象字段约束的检查；移除后该入口不再通过此注解递归校验。
    // 参数 request 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/password/code")
    public ResponseResult sendCode(@Valid @RequestBody AccountRequests.SendCode request, HttpServletRequest http) {
        accounts.sendCode(request, http.getRemoteAddr());
        return ResponseResult.success("若用户名与绑定邮箱一致，验证码将发送至该邮箱，请查收（含垃圾邮件）");
    }

    // 重置密码。方法中调用 accounts.reset、http.getRemoteAddr。参数 request（请求，AccountRequests.Reset），http（http，HttpServletRequest）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 request 上的 @Valid。触发 Bean Validation 对对象字段约束的检查；移除后该入口不再通过此注解递归校验。
    // 参数 request 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/password/reset")
    public ResponseResult reset(@Valid @RequestBody AccountRequests.Reset request, HttpServletRequest http) {
        accounts.reset(request, http.getRemoteAddr());
        return ResponseResult.success("密码已重置，请使用新密码登录");
    }
}
