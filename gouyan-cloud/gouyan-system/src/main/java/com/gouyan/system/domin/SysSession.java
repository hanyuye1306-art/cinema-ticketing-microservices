/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.domin。
 * 文件职责：领域数据对象，用 Java 字段承接业务数据，供映射或响应组装使用。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.domin;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 场次实体类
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
public class SysSession implements Serializable {

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = 8544223680137439283L;

    //场次id
    private Long sessionId;

    //影院id
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "场次所属影院不能为空")
    private Long cinemaId;

    //影厅id
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "场次所在影厅不能为空")
    private Long hallId;

    //该场次语言版本
    // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
    @NotBlank(message = "场次电影语言版本不能为空")
    private String languageVersion;

    //电影id
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "场次安排电影不能为空")
    private Long movieId;

    //电影播放时段id
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "场次播放时段不能为空")
    private Long movieRuntimeId;

    //场次日期
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "场次日期不能为空")
    // 指定 Jackson 读写 JSON 时使用的格式；移除后使用默认格式或其他配置。
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd")
    private LocalDate sessionDate;

    //场次状态, true表示上映中, false表示已下架
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "场次状态不能为空")
    private Boolean sessionState;

    //场次票价
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "场次票价不能为空")
    // 按十进制配置校验数值下限；移除后此约束失效。
    @javax.validation.constraints.DecimalMin(value = "0", message = "场次票价不能为负数")
    private Double sessionPrice;

    //场次提示
    private String sessionTips;

    //场次座位信息
    // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
    @NotBlank(message = "场次座位信息不能为空")
    private String sessionSeats;

    // seatNums 保存座位Nums，Integer 整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Integer seatNums;


    //多表连接
    private SysCinema sysCinema;

    // sysHall 保存影厅，SysHall 类型。private 将访问限制在所属类内。
    private SysHall sysHall;

    // sysMovie 保存电影，SysMovie 类型。private 将访问限制在所属类内。
    private SysMovie sysMovie;

    // sysMovieRuntime 保存电影时长，SysMovieRuntime 类型。private 将访问限制在所属类内。
    private SysMovieRuntime sysMovieRuntime;
}
