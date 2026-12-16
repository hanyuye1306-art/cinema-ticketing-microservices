/*
 * 所在模块：gouyan-gateway。 包：com.example.gouyangateway.config。
 * 文件职责：配置类，将项目需要的设置或框架对象接入 Spring。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.example.gouyangateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * 路由限流配置
 */
// 声明 Spring 配置类，使其被发现并处理其中的 Bean 定义；移除后需要其他注册入口。
@Configuration
// public 允许其他类访问。
public class RateLimiterConfiguration
{
    // remoteAddrKeyResolver。方法中调用 exchange.getRequest。返回 KeyResolver。
    // 把方法返回的对象注册到 Spring 容器，供框架查找或依赖注入；移除后 Spring 不会通过该方法注册对象。
    @Bean(value = "remoteAddrKeyResolver")
    public KeyResolver remoteAddrKeyResolver()
    {
        // 箭头左边是网关传入的当前 HTTP 交换对象，右边从请求取远端 IP 并包装为 Mono（异步单值）。
        // 只有路由把这个 Bean 选作限流键解析器时，相同 IP 的请求才会按同一个键计数。
        return exchange -> Mono.just(exchange.getRequest().getRemoteAddress().getAddress().getHostAddress());
    }
}
