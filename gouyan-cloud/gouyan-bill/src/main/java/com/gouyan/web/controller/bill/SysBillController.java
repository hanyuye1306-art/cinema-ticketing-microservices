/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill。
 * 文件职责：HTTP 请求入口，负责接收参数、调用下层并形成响应。
 * 阅读位置：从本类可继续追踪 SysBillService、BillMovieQueryService、BillPaymentService 的实现或映射。
 */
package com.gouyan.web.controller.bill;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.system.domin.SysBill;
import com.gouyan.system.domin.vo.SysBillVo;
import com.gouyan.web.controller.bill.service.SysBillService;
import com.gouyan.web.controller.bill.service.BillMovieQueryService;
import com.gouyan.web.controller.bill.service.BillPaymentService;
import com.gouyan.web.controller.bill.service.OrderPaymentExpiredException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// public 允许其他类访问。继承 BaseController，可复用父类成员。
public class SysBillController extends BaseController {

    // sysBillService 保存订单业务服务，SysBillService 类型。在 findAll、findById、add、delete 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysBillService sysBillService;

    // billMovieQueryService 保存订单电影Query业务服务，BillMovieQueryService 类型。在 findMovieById 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private BillMovieQueryService billMovieQueryService;

    // billPaymentService 保存订单Payment业务服务，BillPaymentService 类型。在 update 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private BillPaymentService billPaymentService;

    // 查询符合条件的记录。方法中调用 sysBillService.findAll。参数 sysBill（订单，SysBill）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    @GetMapping("/sysBill")
    public ResponseResult findAll(SysBill sysBill){
        startPage();
        List<SysBill> data = sysBillService.findAll(sysBill);
        return getResult(data);
    }

    // 按标识查询。方法中调用 sysBillService.findById。参数 id（标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 参数 id 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @GetMapping("/sysBill/{id}")
    public ResponseResult findById(@PathVariable Long id){
        return getResult(sysBillService.findById(id));
    }

    /**
     * 通过 OpenFeign 调用电影服务查询订单关联的电影信息。
     */
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 此入口演示跨服务调用。通过注入的 BillMovieQueryService 调用 Hystrix 代理，再由 Feign 请求电影服务的 /sysMovie/{id}。
    // 参数 movieId 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    // 参数 token 上的 @RequestHeader。从 HTTP 请求头取值；移除后不会按配置的头名绑定参数。
    @GetMapping("/sysBill/movie/{movieId}")
    public ResponseResult findMovieById(@PathVariable Long movieId,
                                        @RequestHeader(value = "Token", required = false) String token){
        return billMovieQueryService.findMovieById(movieId, token);
    }

    // 新增记录。方法中调用 sysBillService.add。参数 sysBill（订单，SysBill）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 sysBill 上的 @Validated。启用 Spring 校验或选定校验分组，分组决定采用哪些约束；移除后这里的校验触发或分组规则会改变。
    // 参数 sysBill 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PostMapping("/sysBill")
    public ResponseResult add(@Validated @RequestBody SysBill sysBill){
        Object obj = sysBillService.add(sysBill);
        // if 检查 (obj instanceof Integer)，成立时立即返回并跳过后续语句。
        if(obj instanceof Integer){
            return getResult((Integer) obj);
        }
        return getResult(obj);
    }

    // 更新已有记录。方法中调用 billPaymentService.updateBill。参数 sysBillVo（订单Vo，SysBillVo）。返回 统一 HTTP 响应 ResponseResult。
    // 将 PUT 请求映射到方法；移除后此路径的 PUT 请求不会经此映射进入方法。
    // 订单详情发来的 PUT 由 BillPaymentService 接手，同一个事务内锁定订单及场次并写回座位和票房。
    // 参数 sysBillVo 上的 @RequestBody。把 HTTP 请求体反序列化成这个参数的类型；移除后通常走普通参数绑定，JSON 请求体不会按此方式读取。
    @PutMapping("/sysBill")
    public ResponseResult update(@RequestBody SysBillVo sysBillVo){
        return getResult(billPaymentService.updateBill(sysBillVo));
    }

    // paymentExpired。方法中调用 exception.getMessage。参数 exception（exception，OrderPaymentExpiredException）。返回 统一 HTTP 响应 ResponseResult。
    // 将指定异常交给该方法转成 HTTP 响应；移除后该异常交给其他处理器或框架默认处理。
    @ExceptionHandler(OrderPaymentExpiredException.class)
    public ResponseResult paymentExpired(OrderPaymentExpiredException exception) {
        return ResponseResult.error(HttpStatus.CONFLICT.value(), exception.getMessage());
    }

    // 删除指定记录。方法中调用 sysBillService.delete。参数 ids（ids，Long[]）。返回 统一 HTTP 响应 ResponseResult。
    // 将 DELETE 请求映射到方法；移除后此路径的 DELETE 请求不会经此映射进入方法。
    // 参数 ids 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    @DeleteMapping("/sysBill/{ids}")
    public ResponseResult delete(@PathVariable Long[] ids){
        return getResult(sysBillService.delete(ids));
    }

    // todayBoxOffice。方法中调用 sysBillService.todayBoxOffice。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    @GetMapping("todayBoxOffice")
    public ResponseResult todayBoxOffice(){
        return getResult(sysBillService.todayBoxOffice());
    }

}
