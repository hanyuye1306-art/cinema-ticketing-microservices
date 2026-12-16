/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.entity。
 * 文件职责：领域数据对象，用 Java 字段承接业务数据，供映射或响应组装使用。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.movie.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * Movie 模块的查询条件。持久化实体使用 gouyan-system 的 SysMovie，
 * 由 Movie、演员和订单等业务共用，Mapper 结果与写入也使用该实体。
 */
// Lombok 生成取值、设置、相等比较等常用方法；移除后依赖这些方法的调用需要显式实现。
@Data
// Lombok 在编译时生成接收全部字段的构造器；移除后调用方需依赖手写或其他构造器。
@AllArgsConstructor
// Lombok 生成无参构造器，便于框架先创建对象再填字段；移除后需检查反射创建是否仍有无参入口。
@NoArgsConstructor
// Lombok 生成对象的文本表示；移除后会使用其他定义或父类实现。
@ToString
// public 允许其他类访问。
public class SysMovieVo {

    // movieNameCn 保存电影名称Cn，String 文本，保留字符形式。private 将访问限制在所属类内。
    private String movieNameCn;

    // movieNameEn 保存电影名称En，String 文本，保留字符形式。private 将访问限制在所属类内。
    private String movieNameEn;

    // movieAreaId 保存电影地区标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long movieAreaId;

    // movieAgeId 保存电影年代标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long movieAgeId;

    // movieCategoryId 保存电影类别标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long movieCategoryId;

    // startDate 保存起始日期，Date 对象，表示一个时间点。private 将访问限制在所属类内。
    private Date startDate;

    // endDate 保存结束日期，Date 对象，表示一个时间点。private 将访问限制在所属类内。
    private Date endDate;

}
