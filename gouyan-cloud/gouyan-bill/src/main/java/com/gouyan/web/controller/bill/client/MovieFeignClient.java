/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.client。
 * 文件职责：跨服务调用组件，参与构造请求或处理远程调用失败。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.bill.client;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.web.controller.bill.config.FeignTokenRelayConfiguration;
import com.gouyan.web.controller.bill.fallback.MovieFeignFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 通过 Eureka 服务名调用电影服务。
 */
// 用接口描述远程 HTTP 调用；name 指定目标服务，configuration 指定客户端配置，fallbackFactory 提供失败时的实现。移除后接口不再声明 Feign 客户端。
@FeignClient(name = "gouyan-movie", configuration = FeignTokenRelayConfiguration.class,
        fallbackFactory = MovieFeignFallbackFactory.class)
// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface MovieFeignClient {

    // SysBillController → BillMovieQueryServiceImpl → 本接口的 Feign 代理。
    // id 替换远端路径变量，Token 放入 HTTP 请求头。Ribbon 根据 gouyan-movie 服务名选取实例。
    /**
     * 按电影服务名解析目标实例并请求详情。
     * @param id 绑定到远端路径的电影主键
     * @param token 传给电影服务的会话请求头
     * @return 电影详情响应或客户端降级响应
     */
    // 告诉 Feign 生成 GET /sysMovie/{id} 请求；移除后客户端契约无法从该注解确定 HTTP 方法和路径。
    // 参数 id 上的 @PathVariable。把 Java 参数 id 写入远端 URL 的 {id}；移除这项绑定后 Feign 无法按此方式替换占位符。
    // 参数 token 上的 @RequestHeader。将 token 参数写入出站 HTTP 的 Token 请求头；移除后不能由此参数绑定请求头。
    @GetMapping("/sysMovie/{id}")
    ResponseResult findById(@PathVariable("id") Long id, @RequestHeader("Token") String token);
}
