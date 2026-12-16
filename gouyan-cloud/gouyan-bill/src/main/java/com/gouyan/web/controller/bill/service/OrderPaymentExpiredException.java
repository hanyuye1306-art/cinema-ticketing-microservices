/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.service。
 * 文件职责：承载 OrderPaymentExpiredException 相关的类型和操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.bill.service;

// public 允许其他类访问。继承 RuntimeException，可复用父类成员。
public class OrderPaymentExpiredException extends RuntimeException {

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = 4288490447261565952L;
    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。
    public OrderPaymentExpiredException() {
        super("订单已超过15分钟支付时限，请重新下单");
    }
}
