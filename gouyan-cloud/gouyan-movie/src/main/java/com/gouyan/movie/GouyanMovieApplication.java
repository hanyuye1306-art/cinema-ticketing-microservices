/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie。
 * 文件职责：Spring Boot 启动入口，负责创建容器并加载该服务的配置。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.movie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.hystrix.EnableHystrix;
import org.springframework.context.annotation.ComponentScan;

// 组合配置类、自动配置与组件扫描；移除后启动类失去这组默认配置。括号中的 exclude 可排除指定自动配置。
@SpringBootApplication
// 扩展 Spring 扫描的包，让业务模块能够加载指定包中的组件；移除后只剩其他扫描规则覆盖的组件。
@ComponentScan(basePackages = {"com.anji.captcha", "com.gouyan"})
// 启用 Hystrix 断路器集成，使受保护的方法具备隔离和失败回退；移除后需其他配置启用这套代理。
@EnableHystrix
// public 允许其他类访问。
public class GouyanMovieApplication {

    // JVM 调用 public static void main；static 允许 JVM 在尚未创建对象时直接调用，void 表示不返回值。SpringApplication.run 启动应用并接收 args 中的命令行配置。
    public static void main(String[] args) {
        SpringApplication.run(GouyanMovieApplication.class, args);
    }

}
