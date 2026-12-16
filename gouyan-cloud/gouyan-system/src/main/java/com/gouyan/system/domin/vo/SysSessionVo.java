/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.domin.vo。
 * 文件职责：领域数据对象，用 Java 字段承接业务数据，供映射或响应组装使用。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.domin.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

// Lombok 生成无参构造器，便于框架先创建对象再填字段；移除后需检查反射创建是否仍有无参入口。
@NoArgsConstructor
// Lombok 在编译时生成接收全部字段的构造器；移除后调用方需依赖手写或其他构造器。
@AllArgsConstructor
// Lombok 生成取值、设置、相等比较等常用方法；移除后依赖这些方法的调用需要显式实现。
@Data
// public 允许其他类访问。与 Serializable 建立接口关系，供调用方按约定使用。
public class SysSessionVo implements Serializable {

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = -6725702507714309611L;

    // cinemaId 保存影院标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long cinemaId;

    // hallId 保存影厅标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long hallId;

    // movieId 保存电影标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long movieId;

    // movieRuntimeId 保存电影时长标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long movieRuntimeId;

    // sessionDate 保存场次日期，LocalDate 类型。private 将访问限制在所属类内。
    // 指定 Jackson 读写 JSON 时使用的格式；移除后使用默认格式或其他配置。
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd")
    private LocalDate sessionDate;

}
