/*
 * 所在模块：gouyan-framework。 包：com.gouyan.framework.config。
 * 文件职责：配置类，将项目需要的设置或框架对象接入 Spring。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.framework.config;

import com.gouyan.common.file.FileUploadUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


// 声明 Spring 配置类，使其被发现并处理其中的 Bean 定义；移除后需要其他注册入口。
@Configuration
// public 允许其他类访问。与 WebMvcConfigurer 建立接口关系，供调用方按约定使用。
public class CorsConfig implements WebMvcConfigurer {
    // allowedOrigins 保存allowedOrigins，String[] 字符串数组。在 addCorsMappings 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final String[] allowedOrigins;
    // files 保存files，FileUploadUtils 类型。在 addResourceHandlers 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final FileUploadUtils files;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 allowedOrigins（allowedOrigins，String[]），files（files，FileUploadUtils）。
    // 参数 allowedOrigins 上的 @Value。从 Spring 配置注入值，冒号后的内容是缺省值；移除后这里不再从配置取值。
    public CorsConfig(@Value("${gouyan.cors.allowed-origins:http://127.0.0.1:8080,http://localhost:8080,http://127.0.0.1:8888,http://localhost:8888}")
                      String[] allowedOrigins, FileUploadUtils files) {
        this.allowedOrigins = allowedOrigins;
        this.files = files;
    }

    // addResourceHandlers。方法中调用 files.getImageDirectory、uploadLocation.endsWith、registry.addResourceHandler。参数 registry（registry，ResourceHandlerRegistry）。返回 void（无结果值）。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadLocation = files.getImageDirectory().toUri().toASCIIString();
        if (!uploadLocation.endsWith("/")) {
            uploadLocation += "/";
        }
        registry.addResourceHandler("/images/**")
                .addResourceLocations(uploadLocation, "classpath:/static/images/");
    }

    // addCorsMappings。方法中调用 registry.addMapping。参数 registry（registry，CorsRegistry）。返回 void（无结果值）。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET","HEAD","POST","PUT","DELETE","OPTIONS")
                .allowCredentials(true)
                .maxAge(3600)
                .allowedHeaders("*");
    }
}
