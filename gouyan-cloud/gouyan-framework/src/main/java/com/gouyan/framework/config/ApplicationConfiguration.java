/*
 * 所在模块：gouyan-framework。 包：com.gouyan.framework.config。
 * 文件职责：配置类，将项目需要的设置或框架对象接入 Spring。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.framework.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

// 声明 Spring 配置类，使其被发现并处理其中的 Bean 定义；移除后需要其他注册入口。
@Configuration
//配置要扫描mapper的包
// 注册指定包中的 MyBatis 接口代理；移除后未被其他规则扫描的接口无法注入。
@MapperScan({"com.gouyan.system.mapper", "com.gouyan.movie.mapper"})
// public 允许其他类访问。
public class ApplicationConfiguration {
}
