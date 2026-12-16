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
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.*;
import java.io.Serializable;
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
public class SysActor implements Serializable {

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = -6435332855592125379L;

    //演员id
    private Long actorId;

    //演员名
    // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
    @NotBlank(message = "演员名不能为空")
    private String actorName;

    //演员图片
//    @NotBlank(message = "演员图片不能为空")
    private String actorPhoto;

    //演员身高
    // 限制数值区间；移除后这里的上下界检查失效。
    @Range(min = 100, max = 300, message = "身高需要在1m到3m之间")
    private Double actorHeight;

    // actorAge 保存演员年代，Integer 整数对象，可表示缺失值 null。private 将访问限制在所属类内。
    // 校验数值下限；移除后此处不再检查最小值。
    @Min(value = 0, message = "年龄不得低于0")
    // 校验数值上限；移除后此处不再检查最大值。
    @Max(value = 100, message = "年龄不得高于100")
    //演员年龄
    private Integer actorAge;

    // actorGender 保存演员Gender，Boolean 对象，可区分真、假和未提供。private 将访问限制在所属类内。
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(message = "性别不能为空")
    //演员性别
    private Boolean actorGender;

//    @NotBlank(message = "毕业院校不得为空")
    //演员毕业院校
    private String actorSchool;

    //演员民族
    private String actorNation;

    //演员血型
    private String actorBloodType;

    //演员星座
    private String actorConstellation;

    //演员国籍
    private String actorNationality;

    //演员详细信息
    private String actorInformation;

    // movieList 保存电影列表，List 顺序集合，尖括号限定元素类型 List<SysMovie>。private 将访问限制在所属类内。
    private List<SysMovie> movieList;

    // actorRoleList 保存演员角色列表，List 顺序集合，尖括号限定元素类型 List<SysActorRole>。private 将访问限制在所属类内。
    private List<SysActorRole> actorRoleList;

}
