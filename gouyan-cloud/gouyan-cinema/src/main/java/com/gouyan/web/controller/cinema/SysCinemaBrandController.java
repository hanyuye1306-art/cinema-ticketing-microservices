/*
 * 所在模块：gouyan-cinema。 包：com.gouyan.web.controller.cinema。
 * 文件职责：HTTP 请求入口，负责接收参数、调用下层并形成响应。
 * 阅读位置：从本类可继续追踪 SysCinemaBrandService 的实现或映射。
 */
package com.gouyan.web.controller.cinema;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.system.domin.SysCinemaBrand;
import com.gouyan.system.service.SysCinemaBrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// public 允许其他类访问。继承 BaseController，可复用父类成员。
public class SysCinemaBrandController extends BaseController {
    // sysCinemaBrandService 保存影院品牌业务服务，SysCinemaBrandService 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysCinemaBrandService sysCinemaBrandService;

    // 查询符合条件的记录。方法中调用 sysCinemaBrandService.findAll。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    @GetMapping("/sysCinemaBrand")
    public ResponseResult findAll(){
        startPage();
        List<SysCinemaBrand> data = sysCinemaBrandService.findAll();
        return getResult(data);
    }

    // 按标识查询。方法中调用 sysCinemaBrandService.findById。参数 id（标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 参数 id 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @GetMapping("/sysCinemaBrand/{id}")
    public ResponseResult findById(@PathVariable Long id){
        return getResult(sysCinemaBrandService.findById(id));
    }

    // 新增记录。方法中调用 sysCinemaBrandService.add。参数 sysCinemaBrand（影院品牌，SysCinemaBrand）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 sysCinemaBrand 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 sysCinemaBrand 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/sysCinemaBrand")
    public ResponseResult add(@Validated @RequestBody SysCinemaBrand sysCinemaBrand){
        return getResult(sysCinemaBrandService.add(sysCinemaBrand));
    }


    // 更新已有记录。方法中调用 sysCinemaBrandService.update。参数 sysCinemaBrand（影院品牌，SysCinemaBrand）。返回 统一 HTTP 响应 ResponseResult。
    // 将 PUT 请求映射到方法；移除后此路径的 PUT 请求不会经此映射进入方法。
    // 参数 sysCinemaBrand 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 sysCinemaBrand 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PutMapping("/sysCinemaBrand")
    public ResponseResult update(@Validated @RequestBody SysCinemaBrand sysCinemaBrand){
        return getResult(sysCinemaBrandService.update(sysCinemaBrand));
    }

    // 删除指定记录。方法中调用 sysCinemaBrandService.delete。参数 ids（ids，Long[]）。返回 统一 HTTP 响应 ResponseResult。
    // 将 DELETE 请求映射到方法；移除后此路径的 DELETE 请求不会经此映射进入方法。
    // 参数 ids 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @DeleteMapping("/sysCinemaBrand/{ids}")
    public ResponseResult delete(@PathVariable Long[] ids){
        return getResult(sysCinemaBrandService.delete(ids));
    }
}
