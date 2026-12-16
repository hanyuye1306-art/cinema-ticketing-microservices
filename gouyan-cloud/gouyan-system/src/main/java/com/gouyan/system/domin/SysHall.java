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

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;


// Lombok 在编译时生成接收全部字段的构造器；移除后调用方需依赖手写或其他构造器。
@AllArgsConstructor
// Lombok 生成无参构造器，便于框架先创建对象再填字段；移除后需检查反射创建是否仍有无参入口。
@NoArgsConstructor
// Lombok 生成取值、设置、相等比较等常用方法；移除后依赖这些方法的调用需要显式实现。
@Data
// Lombok 生成对象的文本表示；移除后会使用其他定义或父类实现。
@ToString
// public 允许其他类访问。与 Serializable 建立接口关系，供调用方按约定使用。
public class SysHall implements Serializable {
    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = -4605253029245777235L;

    // cinemaId 保存影院标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long cinemaId;

    // hallId 保存影厅标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long hallId;

    // hallName 保存影厅名称，String 文本，保留字符形式。private 将访问限制在所属类内。
    // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
    @NotBlank(message = "影厅名称不能为空")
    private String hallName;

    // hallCategoryId 保存影厅类别标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "影厅分类id不能为空")
    private Long hallCategoryId;

    //排开始标号：'1' / 'A' 等
    private String rowStart;

    //影厅排数
    // 校验数值下限；移除后此处不再检查最小值。
    @Min(value = 3, message = "排数不能小于3")
    // 校验数值上限；移除后此处不再检查最大值。
    @Max(value = 50, message = "排数不能大于50")
    private Integer rowNums;

    //每排座位数
    // 校验数值下限；移除后此处不再检查最小值。
    @Min(value = 3, message = "每排座位数不能小于3")
    // 校验数值上限；移除后此处不再检查最大值。
    @Max(value = 50, message = "每排座位数不能大于50")
    private Integer seatNumsRow;

    //总可用座位数，可以通过安排座位禁用指定座位
    // 校验数值下限；移除后此处不再检查最小值。
    @Min(value = 9, message = "座位数不能小于9")
    // 校验数值上限；移除后此处不再检查最大值。
    @Max(value = 2500, message = "座位数不能大于2500")
    private Integer seatNums;

    //座位的状态，使用json存储每个座位的状态，0表示可用，2表示禁用(1表示售出，在场次表中统计)
    private String seatState;

    // hallState 保存影厅State，Boolean 对象，可区分真、假和未提供。private 将访问限制在所属类内。
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "影厅状态不能为空")
    private Boolean hallState;


    //影厅表的多表连接
    private SysCinema sysCinema;

    // sysHallCategory 保存影厅类别，SysHallCategory 类型。private 将访问限制在所属类内。
    private SysHallCategory sysHallCategory;
}
