/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.config。
 * 文件职责：配置类，将项目需要的设置或框架对象接入 Spring。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.bill.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

// 声明 Spring 配置类，使其被发现并处理其中的 Bean 定义；移除后需要其他注册入口。
@Configuration
// public 允许其他类访问。
public class RibbonConfiguration {
    // movieRibbonRestTemplate。方法中调用 factory.setConnectTimeout、factory.setReadTimeout。返回 RestTemplate。
    // 把方法返回的对象注册到 Spring 容器，供框架查找或依赖注入；移除后 Spring 不会通过该方法注册对象。
    @Bean
    // 给 RestTemplate 安装按服务名选实例的拦截逻辑；移除后 URL 主机部分按普通主机名处理。
    @LoadBalanced
    public RestTemplate movieRibbonRestTemplate() {
        // 连接超时为 1000 毫秒，读响应超时为 4000 毫秒。构造出的客户端由 RibbonMovieController 按 Bean 名注入。
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1000);
        factory.setReadTimeout(4000);
        return new RestTemplate(factory);
    }
}
