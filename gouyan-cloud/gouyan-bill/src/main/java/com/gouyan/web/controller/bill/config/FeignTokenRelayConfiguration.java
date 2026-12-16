/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.config。
 * 文件职责：配置类，将项目需要的设置或框架对象接入 Spring。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.bill.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 将入口请求的 JWT Token 传递给下游电影服务。
 */
// 声明 Spring 配置类，使其被发现并处理其中的 Bean 定义；移除后需要其他注册入口。
@Configuration
// public 允许其他类访问。
public class FeignTokenRelayConfiguration {

    // tokenRelayRequestInterceptor。方法中调用 attributes.getRequest、request.getHeader、token.isEmpty、requestTemplate.header。返回 RequestInterceptor。
    // 把方法返回的对象注册到 Spring 容器，供框架查找或依赖注入；移除后 Spring 不会通过该方法注册对象。
    @Bean
    public RequestInterceptor tokenRelayRequestInterceptor() {
        // 返回一个 Feign 请求拦截器。此 Lambda 在 Feign 生成 HTTP 请求时接收请求模板，并尝试读取当前线程绑定的来访请求。
        // Hystrix 隔离线程未必能读到原请求上下文，MovieFeignClient 因此还声明了显式 Token 参数。
        return requestTemplate -> {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            // if 检查 (attributes == null)，成立时立即返回并跳过后续语句。
            if (attributes == null) {
                return;
            }
            HttpServletRequest request = attributes.getRequest();
            String token = request.getHeader("Token");
            if (token != null && !token.isEmpty()) {
                requestTemplate.header("Token", token);
            }
        };
    }
}
