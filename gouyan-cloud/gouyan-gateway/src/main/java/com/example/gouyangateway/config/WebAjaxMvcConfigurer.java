/*
 * 所在模块：gouyan-gateway。 包：com.example.gouyangateway.config。
 * 文件职责：配置类，将项目需要的设置或框架对象接入 Spring。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.example.gouyangateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

// 声明 Spring 配置类，使其被发现并处理其中的 Bean 定义；移除后需要其他注册入口。
@Configuration
// public 允许其他类访问。
public class WebAjaxMvcConfigurer {

    // Arrays.asList 把数组视作 List，给下面的跨域配置方法传入所需的集合类型。
    // 预检结果允许浏览器缓存 3600 秒，后续同类请求可在有效期内复用。
    // corsWebFilter。方法中调用 cors.setAllowedOrigins、cors.setAllowedMethods、cors.addAllowedHeader、cors.setAllowCredentials、cors.setMaxAge。参数 allowedOrigins（allowedOrigins，String[]）。返回 CorsWebFilter。
    // 把方法返回的对象注册到 Spring 容器，供框架查找或依赖注入；移除后 Spring 不会通过该方法注册对象。
    // 参数 allowedOrigins 上的 @Value。从 Spring 配置注入值，冒号后的内容是缺省值；移除后这里不再从配置取值。
    @Bean
    public CorsWebFilter corsWebFilter(
            @Value("${gouyan.cors.allowed-origins:http://127.0.0.1:8080,http://localhost:8080,http://127.0.0.1:8888,http://localhost:8888}")
            String[] allowedOrigins) {
        // 浏览器跨源访问时会检查响应许可；从配置取允许的来源，再配置方法、请求头及凭据。
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(Arrays.asList(allowedOrigins));
        cors.setAllowedMethods(Arrays.asList("GET", "HEAD", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.addAllowedHeader("*");
        cors.setAllowCredentials(true);
        cors.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource routes = new UrlBasedCorsConfigurationSource();
        // /** 让这份策略覆盖所有网关路径；返回的 CorsWebFilter 由 WebFlux 在处理请求时执行。
        routes.registerCorsConfiguration("/**", cors);
        return new CorsWebFilter(routes);
    }
}
