/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.mapper;

import com.gouyan.system.domin.LoginUser;
import com.gouyan.system.domin.SysUser;
import com.gouyan.system.domin.vo.SysUserVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysUserMapper {
    // 查询符合条件的记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysUser（用户，SysUser）。返回 记录集合，元素类型为 SysUser。
    List<SysUser> findAll(SysUser sysUser);

    // 按标识查询。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 SysUser。
    SysUser findById(Long id);

    // 按名称查询。由 MyBatis 代理使用方法名查找映射语句。参数 userName（用户名称，String）。返回 SysUser。
    SysUser findByName(String userName);

    // 新增记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysUser（用户，SysUser）。返回 int。
    int add(SysUser sysUser);

    // 更新已有记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysUser（用户，SysUser）。返回 int。
    int update(SysUser sysUser);

    // 更新密码。由 MyBatis 代理使用方法名查找映射语句。参数 userId（用户标识，Long），password（密码，String），email（邮箱，String）。返回 int。
    // 参数 userId 上的 @Param。给 MyBatis 方法参数指定 XML 可引用的名字；移除后映射中同名占位符可能无法取值。
    // 参数 password 上的 @Param。给 MyBatis 方法参数指定 XML 可引用的名字；移除后映射中同名占位符可能无法取值。
    // 参数 email 上的 @Param。给 MyBatis 方法参数指定 XML 可引用的名字；移除后映射中同名占位符可能无法取值。
    int resetPassword(@Param("userId") Long userId, @Param("password") String password,
                      @Param("email") String email);

    // 删除指定记录。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 int。
    int delete(Long id);

    // findLoginUser。由 MyBatis 代理使用方法名查找映射语句。参数 sysUserVo（用户Vo，SysUserVo）。返回 LoginUser。
    LoginUser findLoginUser(SysUserVo sysUserVo);

    /**
     * 查出指定名字用户的所有id
     * @param userName
     * @return
     */
    List<Long> findUsersByName(String userName);
}
