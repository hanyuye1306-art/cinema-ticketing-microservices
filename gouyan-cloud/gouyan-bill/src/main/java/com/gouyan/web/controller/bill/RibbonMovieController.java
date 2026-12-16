/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill。
 * 文件职责：HTTP 请求入口，负责接收参数、调用下层并形成响应。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.bill;

import com.gouyan.common.response.ResponseResult;
import com.netflix.loadbalancer.ILoadBalancer;
import com.netflix.loadbalancer.IRule;
import com.netflix.loadbalancer.Server;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.netflix.ribbon.SpringClientFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// 给控制器或方法声明 HTTP 路径等匹配条件；类上的路径与方法路径组合，移除会改变路由匹配。
@RequestMapping("/sysBill/ribbon")
// public 允许其他类访问。继承 BaseController，可复用父类成员。
public class RibbonMovieController extends BaseController {
    // MOVIE 保存电影，String 文本，保留字符形式。在 movie、instances 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final String MOVIE = "gouyan-movie";
    // restTemplate 保存restTemplate，RestTemplate 类型。在 movie 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final RestTemplate restTemplate;
    // clients 保存clients，SpringClientFactory 类型。在 instances 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SpringClientFactory clients;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 restTemplate（restTemplate，RestTemplate），clients（clients，SpringClientFactory）。
    // 参数 restTemplate 上的 @Qualifier。同类型存在多个 Spring 对象时按限定名选择；移除后可能出现无法确定注入对象的错误。
    public RibbonMovieController(@Qualifier("movieRibbonRestTemplate") RestTemplate restTemplate,
                                 SpringClientFactory clients) {
        this.restTemplate = restTemplate;
        this.clients = clients;
    }

    // movie。方法中调用 headers.set、restTemplate.exchange。参数 id（标识，long），token（令牌，String）。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    // 参数 id 上的 @PathVariable。从 URL 路径占位符取值并转换成参数类型；移除后参数不会从该路径位置绑定。
    // 参数 token 上的 @RequestHeader。从 HTTP 请求头取值；移除后不会按配置的头名绑定参数。
    @GetMapping("/movie/{id}")
    public ResponseResult movie(@PathVariable long id, @RequestHeader("Token") String token) {
        // 调用链：账单 Ribbon 演示接口 → 带 @LoadBalanced 的 RestTemplate → Ribbon 选电影实例 → 电影 Controller。
        // 先把来访的 Token 转到远端请求；{id} 由参数 id 替换，然后以 GET 发出并取出响应体。
        HttpHeaders headers = new HttpHeaders();
        headers.set("Token", token);
        return restTemplate.exchange("http://" + MOVIE + "/sysMovie/{id}", HttpMethod.GET,
                new HttpEntity<>(headers), ResponseResult.class, id).getBody();
    }

    // instances。方法中调用 clients.getLoadBalancer、clients.getInstance、data.put、rule.getClass、balancer.getAllServers。返回 统一 HTTP 响应 ResponseResult。
    // 将 GET 请求映射到方法，通常用于查询；移除后此映射不再注册。
    @GetMapping("/instances")
    public ResponseResult instances() {
        // SpringClientFactory 按服务名取该服务专用的负载均衡器和实例挑选规则；此方法只展示状态。
        ILoadBalancer balancer = clients.getLoadBalancer(MOVIE);
        IRule rule = clients.getInstance(MOVIE, IRule.class);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("rule", rule.getClass().getName());
        data.put("allInstances", describe(balancer.getAllServers()));
        data.put("reachableInstances", describe(balancer.getReachableServers()));
        return getResult(data);
    }

    // describe。方法中调用 servers.stream、instance.put、server.getId、server.getHost、server.getPort。参数 servers（servers，List<Server>）。返回 记录集合，元素类型为 Map<String, Object>。
    private List<Map<String, Object>> describe(List<Server> servers) {
        // stream 把 List 转为可逐项处理的数据流；map 的 Lambda 将每个 Server 转成一个 Map。
        // Map<String, Object> 表示键是字符串，值可同时容纳主机名和数值端口；collect 最后把这些 Map 收成 List。
        return servers.stream().map(server -> {
            Map<String, Object> instance = new LinkedHashMap<>();
            instance.put("id", server.getId());
            instance.put("host", server.getHost());
            instance.put("port", server.getPort());
            return instance;
        }).collect(Collectors.toList());
    }
}
