/*
 * 所在模块：gouyan-eureka。 包：com.example.gouyaneureka。
 * 文件职责：Spring Boot 启动入口，负责创建容器并加载该服务的配置。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.example.gouyaneureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka 注册中心的启动入口。peer1 与 peer2 使用独立端口，并分别配置对端注册中心。
 * 客户端通过注册、续约和拉取注册表维护服务发现信息。
 */
// 组合配置类、自动配置与组件扫描；移除后启动类失去这组默认配置。括号中的 exclude 可排除指定自动配置。
@SpringBootApplication
// 启用 Eureka 注册中心端点，接收服务注册和续约并提供注册表；移除后只有普通 Spring Boot 应用。
// 本项目运行同一个入口两次，分别加载 application-peer1.yml 与 application-peer2.yml。
// 7001 的 defaultZone 指向 7002，7002 反向指向 7001，节点互注册并同步注册信息。
// 账单、电影等应用在各自配置中提供两个入口，可从可用节点继续拉取注册表。
// 客户端启动后上报服务名和实例地址，定期续约。调用方从缓存查目标，Eureka 不转发业务请求。
@EnableEurekaServer
// public 允许其他类访问。
public class GouyanEurekaApplication {

    // JVM 调用 public static void main；static 允许 JVM 在尚未创建对象时直接调用，void 表示不返回值。SpringApplication.run 启动应用并接收 args 中的命令行配置。
    public static void main(String[] args) {
        SpringApplication.run(GouyanEurekaApplication.class, args);
    }

}
