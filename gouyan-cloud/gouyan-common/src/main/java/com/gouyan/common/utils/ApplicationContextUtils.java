/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.utils。
 * 文件职责：工具类，集中提供调用方可复用的操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Spring工厂工具类，用于getBean
 */
// 让 Spring 扫描并管理这个通用组件；移除后若无其他注册方式，注入它的地方可能启动失败。
@Component
// public 允许其他类访问。与 ApplicationContextAware 建立接口关系，供调用方按约定使用。
public class ApplicationContextUtils implements ApplicationContextAware {

    // context 保存context，ApplicationContext 类型。在 setApplicationContext、getBean 中使用。private 将访问限制在所属类内，static 表示由类持有或调用。
    private static ApplicationContext context;

    // 设置ApplicationContext。参数 applicationContext（applicationContext，ApplicationContext）。返回 void（无结果值）。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ApplicationContextUtils.context = applicationContext;
    }

    // 访问Bean。方法中调用 context.getBean。参数 beanName（bean名称，String）。返回 Object。
    public static Object getBean(String beanName){
        return context.getBean(beanName);
    }
}
