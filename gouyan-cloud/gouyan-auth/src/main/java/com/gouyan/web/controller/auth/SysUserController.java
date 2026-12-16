/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth。
 * 文件职责：HTTP 请求入口，负责接收参数、调用下层并形成响应。
 * 阅读位置：从本类可继续追踪 SysUserService 的实现或映射。
 */
package com.gouyan.web.controller.auth;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.common.utils.JwtUtil;
import com.gouyan.system.domin.SysUser;
import com.gouyan.system.domin.vo.SysUserVo;
import com.gouyan.system.service.SysUserService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Collections;
import java.util.Objects;
import javax.validation.groups.Default;

// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// public 允许其他类访问。继承 BaseController，可复用父类成员。
public class SysUserController extends BaseController {
    // sysUserService 保存用户业务服务，SysUserService 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysUserService sysUserService;

    // 查询符合条件的记录。方法中调用 sysUserService.findAll。参数 sysUser（用户，SysUser）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    @GetMapping("/sysUser")
    public ResponseResult findAll(SysUser sysUser){
        requireAdministrator();
        startPage();
        List<SysUser> data = sysUserService.findAll(sysUser);
        return getResult(data);
    }

    // 按标识查询。方法中调用 sysUserService.findById。参数 id（标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 参数 id 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @GetMapping("/sysUser/{id}")
    public ResponseResult findById(@PathVariable Long id){
        requireOwnerOrAdministrator(id);
        return getResult(sysUserService.findById(id));
    }

    /**
     * 添加用户请求，注册也在这里
     * @param sysUser
     * @return
     */
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 sysUser 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 sysUser 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/sysUser")
    public ResponseResult add(@Validated({Default.class, SysUser.Create.class}) @RequestBody SysUser sysUser){
        requireAdministrator();
        return getResult(sysUserService.add(sysUser));
    }

    // 更新已有记录。方法中调用 sysUser.getUserId、actor.getRoleId、sysUser.setRoleId、sysUserService.update、actor.getUserId。参数 sysUser（用户，SysUser）。返回 统一 HTTP 响应 ResponseResult。
    // 将 PUT 请求映射到方法；移除后此路径的 PUT 请求不会经此映射进入方法。
    // 参数 sysUser 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 sysUser 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PutMapping("/sysUser")
    public ResponseResult update(@Validated({Default.class, SysUser.Update.class}) @RequestBody SysUser sysUser){
        SysUser actor = requireOwnerOrAdministrator(sysUser.getUserId());
        if (!Long.valueOf(1L).equals(actor.getRoleId())) {
            sysUser.setRoleId(actor.getRoleId());
        }
        int rows = sysUserService.update(sysUser);
        ResponseResult result = getResult(rows);
        if (rows > 0 && actor.getUserId().equals(sysUser.getUserId())
                && !Objects.equals(actor.getUserName(), sysUser.getUserName())) {
            result.put("data", Collections.singletonMap("token", JwtUtil.sign(sysUser.getUserName())));
        }
        return result;
    }

    // 删除指定记录。方法中调用 actor.getUserId、sysUserService.delete。参数 ids（ids，Long[]）。返回 统一 HTTP 响应 ResponseResult。
    // 将 DELETE 请求映射到方法；移除后此路径的 DELETE 请求不会经此映射进入方法。
    // 参数 ids 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @DeleteMapping("/sysUser/{ids}")
    public ResponseResult delete(@PathVariable Long[] ids){
        SysUser actor = requireAdministrator();
        // if 检查 (java.util.Arrays.asList(ids).contains(actor.getUserId()))，成立时抛出异常并中断本次处理。
        if (java.util.Arrays.asList(ids).contains(actor.getUserId())) {
            throw new AuthenticationException("不能删除当前登录账号");
        }
        return getResult(sysUserService.delete(ids));
    }

    //用户登录
    // 给控制器或方法声明 HTTP 路径等匹配条件；类上的路径与方法路径组合，移除会改变路由匹配。
    // 参数 sysUserVo 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @RequestMapping("/sysUser/login")
    public ResponseResult login(@RequestBody SysUserVo sysUserVo){
        return getResult(sysUserService.login(sysUserVo));
    }

    // currentUser。方法中调用 principal.toString、sysUserService.findByName。返回 SysUser。
    private SysUser currentUser() {
        Object principal = SecurityUtils.getSubject().getPrincipal();
        String username = principal == null ? null : JwtUtil.getUsername(principal.toString());
        SysUser user = username == null ? null : sysUserService.findByName(username);
        // if 检查 (user == null)，成立时抛出异常并中断本次处理。
        if (user == null) throw new AuthenticationException("请先登录");
        return user;
    }

    // requireAdministrator。方法中调用 actor.getRoleId。返回 SysUser。
    private SysUser requireAdministrator() {
        SysUser actor = currentUser();
        // if 检查 (!Long.valueOf(1L).equals(actor.getRoleId()))，成立时抛出异常并中断本次处理。
        if (!Long.valueOf(1L).equals(actor.getRoleId())) {
            throw new AuthenticationException("无权管理其他用户");
        }
        return actor;
    }

    // requireOwnerOrAdministrator。方法中调用 actor.getRoleId、actor.getUserId。参数 userId（用户标识，Long）。返回 SysUser。
    private SysUser requireOwnerOrAdministrator(Long userId) {
        SysUser actor = currentUser();
        // if 检查 (!Long.valueOf(1L).equals(actor.getRoleId()) && !actor.getUserId().equals(userId))，成立时抛出异常并中断本次处理。
        if (!Long.valueOf(1L).equals(actor.getRoleId()) && !actor.getUserId().equals(userId)) {
            throw new AuthenticationException("无权访问其他用户资料");
        }
        return actor;
    }
}
