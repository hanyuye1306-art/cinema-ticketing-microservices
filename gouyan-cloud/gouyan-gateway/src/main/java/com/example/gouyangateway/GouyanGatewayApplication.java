/*
 * 所在模块：gouyan-gateway。 包：com.example.gouyangateway。
 * 文件职责：Spring Boot 启动入口，负责创建容器并加载该服务的配置。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.example.gouyangateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

// 显式启用服务发现，通过类路径中的 Eureka 客户端接入注册表；本版本也可由发现客户端依赖触发自动配置。
@EnableDiscoveryClient
// 组合配置类、自动配置与组件扫描；移除后启动类失去这组默认配置。括号中的 exclude 可排除指定自动配置。
// 网关按 application.yml 的 Path 匹配请求，lb:// 后跟 Eureka 中的服务名。
// 例如 /sysMovie/42 经网关匹配后保留原路径，选中电影实例并转发。
// exclude 排除数据源的自动配置，因为网关这一层只做 HTTP 转发和通用过滤。
@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
// public 允许其他类访问。
public class GouyanGatewayApplication {

    // JVM 调用 public static void main；static 允许 JVM 在尚未创建对象时直接调用，void 表示不返回值。SpringApplication.run 启动应用并接收 args 中的命令行配置。
    public static void main(String[] args) {
        // 类名.class 是类对象，Spring 以它为起点加载自动配置和同包下的配置；args 可传入端口等启动参数。
        SpringApplication.run(GouyanGatewayApplication.class, args);
    }

}
