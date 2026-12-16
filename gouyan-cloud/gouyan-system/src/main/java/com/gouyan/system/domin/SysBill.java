/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.domin。
 * 文件职责：领域数据对象，用 Java 字段承接业务数据，供映射或响应组装使用。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.domin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 订单实体类
 */
// Lombok 生成取值、设置、相等比较等常用方法；移除后依赖这些方法的调用需要显式实现。
@Data
// Lombok 生成无参构造器，便于框架先创建对象再填字段；移除后需检查反射创建是否仍有无参入口。
@NoArgsConstructor
// Lombok 在编译时生成接收全部字段的构造器；移除后调用方需依赖手写或其他构造器。
@AllArgsConstructor
// Lombok 生成对象的文本表示；移除后会使用其他定义或父类实现。
@ToString
// public 允许其他类访问。与 Serializable 建立接口关系，供调用方按约定使用。
public class SysBill implements Serializable {

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = -8372231638392907076L;

    // billId 保存订单标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long billId;

    //订单状态，0表示未支付，1表示已完成
    private Boolean billState;

    //下订单的用户id
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "下订单用户不能为空")
    private Long userId;

    //订单所属的场次
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "订单所属场次不能为空")
    private Long sessionId;

    //订单的座位，如：1排10号、A排5号
    // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
    @NotBlank(message = "订单所选座位不能为空")
    private String seats;

    // billDate 保存订单日期，Date 对象，表示一个时间点。private 将访问限制在所属类内。
    private Date billDate;


    //多表连接
    private SysSession sysSession;

    // sysUser 保存用户，SysUser 类型。private 将访问限制在所属类内。
    private SysUser sysUser;

}
