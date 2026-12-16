/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.domin.vo。
 * 文件职责：领域数据对象，用 Java 字段承接业务数据，供映射或响应组装使用。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.domin.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

// Lombok 生成取值、设置、相等比较等常用方法；移除后依赖这些方法的调用需要显式实现。
@Data
// Lombok 生成无参构造器，便于框架先创建对象再填字段；移除后需检查反射创建是否仍有无参入口。
@NoArgsConstructor
// Lombok 在编译时生成接收全部字段的构造器；移除后调用方需依赖手写或其他构造器。
@AllArgsConstructor
// Lombok 生成对象的文本表示；移除后会使用其他定义或父类实现。
@ToString
// public 允许其他类访问。与 Serializable 建立接口关系，供调用方按约定使用。
public class SysCinemaVo implements Serializable {

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = -8324348957825240338L;

    // cinemaName 保存影院名称，String 文本，保留字符形式。private 将访问限制在所属类内。
    private String cinemaName;

    // cinemaBrandId 保存影院品牌标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long cinemaBrandId;

    // cinemaAddress 保存影院来源地址，String 文本，保留字符形式。private 将访问限制在所属类内。
    private String cinemaAddress;

    // cinemaAreaId 保存影院地区标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long cinemaAreaId;

    // isTicketChanged 保存isTicketChanged，Boolean 对象，可区分真、假和未提供。private 将访问限制在所属类内。
    private Boolean isTicketChanged;

    // isRefunded 保存isRefunded，Boolean 对象，可区分真、假和未提供。private 将访问限制在所属类内。
    private Boolean isRefunded;

    // hallCategoryId 保存影厅类别标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long hallCategoryId;

}
