/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.utils。
 * 文件职责：工具类，集中提供调用方可复用的操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.utils;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 从当前绑定的线程上获取请求属性
 */
// public 允许其他类访问。
public class ServletUtil {

    /**
     * 获取所有请求属性
     * @return 请求属性
     */
    public static ServletRequestAttributes getAttributes(){
        return (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    }

    /**
     * 获取request请求对象
     * @return
     */
    public static HttpServletRequest getRequest(){
        return getAttributes().getRequest();
    }

    /**
     * 获取response响应对象
     * @return
     */
    public static HttpServletResponse getResponse(){
        return getAttributes().getResponse();
    }

    /**
     * 获取session域对象
     * @return
     */
    public static HttpSession getSession(){
        return getRequest().getSession();
    }

}
