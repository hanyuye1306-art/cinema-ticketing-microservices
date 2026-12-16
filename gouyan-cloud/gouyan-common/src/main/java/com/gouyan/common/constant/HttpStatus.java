/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.constant。
 * 文件职责：承载 Http状态 相关的类型和操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.constant;

/**
 * 定义常量记录Http状态码
 */
// public 允许其他类访问。
public class HttpStatus {
    /**
     * 成功
     */
    public static final int SUCCESS = 200;

    // BAD_REQUEST 保存请求，int 基本整数类型。public 允许其他类访问，static 表示由类持有或调用，final 限制再次赋值。
    public static final int BAD_REQUEST = 400;

    /**
     * 访问受限，授权过期
     */
    public static final int FORBIDDEN = 403;

    /**
     * 资源，服务未找到
     */
    public static final int NOT_FOUND = 404;

    /**
     * 系统内部错误
     */
    public static final int ERROR = 500;
}
