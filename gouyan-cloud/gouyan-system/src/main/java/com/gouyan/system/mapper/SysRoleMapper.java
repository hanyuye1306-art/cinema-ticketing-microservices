/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.mapper;

import com.gouyan.system.domin.SysResource;
import com.gouyan.system.domin.SysRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysRoleMapper {

    // 查询符合条件的记录。由 MyBatis 代理使用方法名查找映射语句。返回 记录集合，元素类型为 SysRole。
    List<SysRole> findAll();

    // 按标识查询。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 SysRole。
    SysRole findById(Long id);
    // findByRoleId。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 记录集合，元素类型为 SysResource。
    List<SysResource> findByRoleId(Long id);

    // 新增记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysRole（角色，SysRole）。返回 int。
    int add(SysRole sysRole);

    // 更新已有记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysRole（角色，SysRole）。返回 int。
    int update(SysRole sysRole);

    // 删除指定记录。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 int。
    int delete(Long id);

    //给当前角色分配权限
    // 参数 roleId 上的 @Param。给 MyBatis 方法参数指定 XML 可引用的名字；移除后映射中同名占位符可能无法取值。
    // 参数 resourceId 上的 @Param。给 MyBatis 方法参数指定 XML 可引用的名字；移除后映射中同名占位符可能无法取值。
    int addRight(@Param("roleId") Long roleId, @Param("resourceId") Long resourceId);

    // deleteRight。由 MyBatis 代理使用方法名查找映射语句。参数 roleId（角色标识，Long），resourceId（资源标识，Long）。返回 int。
    // 参数 roleId 上的 @Param。给 MyBatis 方法参数指定 XML 可引用的名字；移除后映射中同名占位符可能无法取值。
    // 参数 resourceId 上的 @Param。给 MyBatis 方法参数指定 XML 可引用的名字；移除后映射中同名占位符可能无法取值。
    int deleteRight(@Param("roleId") Long roleId, @Param("resourceId") Long resourceId);

    //查询指定角色的所有三级权限id
    List<Long> findAllRights(Long roleId);

}
