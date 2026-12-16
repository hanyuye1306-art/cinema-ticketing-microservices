/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.mapper;

import com.gouyan.system.domin.SysResource;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysResourceMapper {

    /**
     * 查询所有并包含其父菜单
     * @return
     */
    List<SysResource> findAll();

    /**
     * 查出所有菜单并包含其直接children
     * @return
     */
    List<SysResource> findWithChildren();

    /**
     * 根据父资源权限id查询权限
     * @param id
     * @return
     */
    List<SysResource> findByParentId(Long id);

    /**
     * 查询所有按父子关系的权限
     * @return
     */
    List<SysResource> findAllWithAllChildren();

    // 按标识查询。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 SysResource。
    SysResource findById(Long id);

    // 新增记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysResource（资源，SysResource）。返回 int。
    int add(SysResource sysResource);

    // 更新已有记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysResource（资源，SysResource）。返回 int。
    int update(SysResource sysResource);

    // 删除指定记录。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 int。
    int delete(Long id);

}
