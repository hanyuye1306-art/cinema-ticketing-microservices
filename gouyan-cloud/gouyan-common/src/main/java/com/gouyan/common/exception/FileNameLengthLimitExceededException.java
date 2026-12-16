/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.exception。
 * 文件职责：承载 File名称LengthLimitExceededException 相关的类型和操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.exception;

/**
 * 文件名字长度超过限制异常，用于文件校验
 */
// public 允许其他类访问。继承 RuntimeException，可复用父类成员。
public class FileNameLengthLimitExceededException extends RuntimeException{

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = 1L;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。
    public FileNameLengthLimitExceededException(){

    }

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 message（message，String）。
    public FileNameLengthLimitExceededException(String message){
        super(message);
    }

}
