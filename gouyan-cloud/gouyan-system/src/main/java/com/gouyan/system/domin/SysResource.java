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
import java.io.Serializable;
import java.util.List;

// Lombok 生成取值、设置、相等比较等常用方法；移除后依赖这些方法的调用需要显式实现。
@Data
// Lombok 在编译时生成接收全部字段的构造器；移除后调用方需依赖手写或其他构造器。
@AllArgsConstructor
// Lombok 生成无参构造器，便于框架先创建对象再填字段；移除后需检查反射创建是否仍有无参入口。
@NoArgsConstructor
// Lombok 生成对象的文本表示；移除后会使用其他定义或父类实现。
@ToString
// public 允许其他类访问。与 Serializable 建立接口关系，供调用方按约定使用。
public class SysResource implements Serializable {

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = -4927199756162806554L;

    // id 保存标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long id;

    // name 保存名称，String 文本，保留字符形式。private 将访问限制在所属类内。
    // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
    @NotBlank(message = "菜单名称不能为空")
    private String name;

    // path 保存path，String 文本，保留字符形式。private 将访问限制在所属类内。
    private String path;

    //菜单权限等级
    private Integer level;

    // parentId 保存parent标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long parentId;

    //父菜单
    private SysResource parent;

    //子菜单
    private List<SysResource> children;

}
