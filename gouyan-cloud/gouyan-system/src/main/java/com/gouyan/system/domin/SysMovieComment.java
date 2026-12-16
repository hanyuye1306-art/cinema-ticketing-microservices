/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.domin。
 * 文件职责：领域数据对象，用 Java 字段承接业务数据，供映射或响应组装使用。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.domin;

import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 演员角色实体类
 */
// Lombok 生成取值、设置、相等比较等常用方法；移除后依赖这些方法的调用需要显式实现。
@Data
// Lombok 在编译时生成接收全部字段的构造器；移除后调用方需依赖手写或其他构造器。
@AllArgsConstructor
// Lombok 生成无参构造器，便于框架先创建对象再填字段；移除后需检查反射创建是否仍有无参入口。
@NoArgsConstructor
// Lombok 生成对象的文本表示；移除后会使用其他定义或父类实现。
@ToString
// public 允许其他类访问。与 Serializable 建立接口关系，供调用方按约定使用。
public class SysMovieComment implements Serializable {

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = 1L;

    //电影id
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "评论的电影不存在")
    private Long movieId;

    //用户id
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "评论的用户不存在")
    private Long userId;

    //评论时间
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "评论时间不能为空")
    private Date commentTime;

    //评论内容
    // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
    @NotBlank(message = "评论内容不能为空")
    private String content;

    //评分
    private Double score;


    //评论用户
    SysUser sysUser;

    //评论的电影
    SysMovie sysMovie;

}
