/*
 * 所在模块：gouyan-actor。 包：com.gouyan.web.controller.actor。
 * 文件职责：HTTP 请求入口，负责接收参数、调用下层并形成响应。
 */
package com.gouyan.web.controller.actor;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.system.domin.SysActor;
import com.gouyan.web.controller.actor.service.SysActorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 提供演员档案维护与包含作品信息的演员详情查询。 */
// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// public 允许其他类访问。继承 BaseController，可复用父类成员。
public class SysActorController extends BaseController {
    // sysActorService 保存演员业务服务，SysActorService 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysActorService sysActorService;

    /**
     * 将演员筛选条件交给服务层，并返回分页结果。
     * @param sysActor 从请求参数绑定的演员姓名、性别、学校等筛选条件
     * @return 演员列表及分页信息
     */
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    @GetMapping("/sysActor")
    public ResponseResult findAll(SysActor sysActor){
        startPage();
        List<SysActor> data = sysActorService.findAll(sysActor);
        return getResult(data);
    }

    // 按标识查询。方法中调用 sysActorService.findById。参数 id（标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    @GetMapping("/sysActor/{id}")
    public ResponseResult findById(@PathVariable Long id){
        return getResult(sysActorService.findById(id));
    }

    // 新增记录。方法中调用 sysActorService.add。参数 sysActor（演员，SysActor）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    @PostMapping("/sysActor")
    public ResponseResult add(@Validated @RequestBody SysActor sysActor){
        return getResult(sysActorService.add(sysActor));
    }

    // 更新已有记录。方法中调用 sysActorService.update。参数 sysActor（演员，SysActor）。返回 统一 HTTP 响应 ResponseResult。
    // 将 PUT 请求映射到方法；移除后此路径的 PUT 请求不会经此映射进入方法。
    // 参数 sysActor 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PutMapping("/sysActor")
    public ResponseResult update(@Validated @RequestBody SysActor sysActor){
        return getResult(sysActorService.update(sysActor));
    }

    // 删除指定记录。方法中调用 sysActorService.delete。参数 ids（ids，Long[]）。返回 统一 HTTP 响应 ResponseResult。
    // 将 DELETE 请求映射到方法；移除后此路径的 DELETE 请求不会经此映射进入方法。
    // 参数 ids 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @DeleteMapping("/sysActor/{ids}")
    public ResponseResult delete(@PathVariable Long[] ids){
        return getResult(sysActorService.delete(ids));
    }

    /**
     * 查询演员详情，由服务层加载关联作品。
     * @param id 演员主键
     * @return 演员详情及关联电影信息
     */
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 参数 id 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @GetMapping("/sysActor/find/{id}")
    public ResponseResult findActorById(@PathVariable Long id){
        return getResult(sysActorService.findActorById(id));
    }
}
