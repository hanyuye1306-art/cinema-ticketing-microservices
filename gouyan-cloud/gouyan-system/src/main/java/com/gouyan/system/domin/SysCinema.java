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
import java.util.List;


// Lombok 在编译时生成接收全部字段的构造器；移除后调用方需依赖手写或其他构造器。
@AllArgsConstructor
// Lombok 生成无参构造器，便于框架先创建对象再填字段；移除后需检查反射创建是否仍有无参入口。
@NoArgsConstructor
// Lombok 生成取值、设置、相等比较等常用方法；移除后依赖这些方法的调用需要显式实现。
@Data
// Lombok 生成对象的文本表示；移除后会使用其他定义或父类实现。
@ToString
// public 允许其他类访问。与 Serializable 建立接口关系，供调用方按约定使用。
public class SysCinema implements Serializable {
    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = 8980190042621222736L;

    // cinemaId 保存影院标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    private Long cinemaId;

    // cinemaName 保存影院名称，String 文本，保留字符形式。private 将访问限制在所属类内。
    // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
    @NotBlank(message = "影院名称不能为空")
    private String cinemaName;

    // cinemaBrandId 保存影院品牌标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "影院品牌不能为空")
    private Long cinemaBrandId;

    // cinemaPicture 保存影院图片，String 文本，保留字符形式。private 将访问限制在所属类内。
    private String cinemaPicture;

    // isTicketChanged 保存isTicketChanged，Boolean 对象，可区分真、假和未提供。private 将访问限制在所属类内。
    private Boolean isTicketChanged;

    // isRefunded 保存isRefunded，Boolean 对象，可区分真、假和未提供。private 将访问限制在所属类内。
    private Boolean isRefunded;

    // cinemaAreaId 保存影院地区标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "所属区域id不能为空")
    private Long cinemaAreaId;

    // cinemaAddress 保存影院来源地址，String 文本，保留字符形式。private 将访问限制在所属类内。
    private String cinemaAddress;

    // userId 保存用户标识，Long 长整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "负责人id不能为空")
    private Long userId;

    // entryDate 保存entry日期，LocalDate 类型。private 将访问限制在所属类内。
    // 指定 Jackson 读写 JSON 时使用的格式；移除后使用默认格式或其他配置。
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    private LocalDate entryDate;

    // user 保存用户，SysUser 类型。private 将访问限制在所属类内。
    private SysUser user;

    // sysCinemaBrand 保存影院品牌，SysCinemaBrand 类型。private 将访问限制在所属类内。
    private SysCinemaBrand sysCinemaBrand;

    // sysCinemaArea 保存影院地区，SysCinemaArea 类型。private 将访问限制在所属类内。
    private SysCinemaArea sysCinemaArea;

    //影院存在的影厅类别
    private List<SysHallCategory> sysHallCategoryList;

    //当前影院上映的所有电影，规则：上映的电影指包括今天在内，未来5天有安排目标影片的场次
    private List<SysMovie> sysMovieList;
}
