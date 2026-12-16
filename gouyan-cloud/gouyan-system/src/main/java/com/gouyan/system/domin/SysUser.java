/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.domin。
 * 文件职责：领域数据对象，用 Java 字段承接业务数据，供映射或响应组装使用。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.domin;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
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
public class SysUser implements Serializable {
    // public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。领域数据对象，用 Java 字段承接业务数据，供映射或响应组装使用。
    public interface Create { }
    // public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。领域数据对象，用 Java 字段承接业务数据，供映射或响应组装使用。
    public interface Update { }
    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = -6560780863762795720L;
    //用户id
    // 要求引用有值；移除后 null 不再被这条约束拒绝。
    @NotNull(groups = Update.class, message = "缺少用户ID")
    private Long userId;
    //用户名
    // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
    @NotBlank(message = "用户名不能为空")
    private String userName;
    //密码
    // 要求字符串非空且含非空白字符；移除后空白值可通过这项检查。
    @NotBlank(groups = Create.class, message = "密码不能为空")
    // 限制字符串长度或集合元素数；移除后这项上下界检查失效。
    @Size(groups = Create.class, min = 6, max = 16, message = "密码长度为6到16个字符")
    // 用正则表达式检查非空字符串的格式；移除后此模式不再约束输入。
    @Pattern(groups = Update.class, regexp = "(?s)(?:|(?=.{6,16}$).*\\S.*)", message = "新密码须为6到16个字符，留空则保持原密码")
    // 显式指定 JSON 属性名或读写方式；移除后使用默认名称和可见性规则。
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    //盐
    // 显式指定 JSON 属性名或读写方式；移除后使用默认名称和可见性规则。
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String salt;
    //邮箱
    // 校验非空值的邮箱格式；移除后此处不检查邮箱格式。
    @Email(message = "邮箱格式有误")
    private String email;
    //电话号码
    // 用正则表达式检查非空字符串的格式；移除后此模式不再约束输入。
    @Pattern(regexp = "^(?:1[3-9]\\d{9})?$", message = "电话号码格式有错")
    private String phoneNumber;
    //性别
    private Boolean sex;
    //用户头像
    private String userPicture;
    //用户对应的角色id，为简化操作，采用1对1
    private Long roleId;
    //用户信息
    private String information;

    //用户的角色
    private SysRole sysRole;
}
