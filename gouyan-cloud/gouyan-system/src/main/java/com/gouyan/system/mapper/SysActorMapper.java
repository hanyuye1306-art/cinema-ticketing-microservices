/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.mapper;

import com.gouyan.system.domin.SysActor;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysActorMapper {
    // 查询符合条件的记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysActor（演员，SysActor）。返回 记录集合，元素类型为 SysActor。
    List<SysActor> findAll(SysActor sysActor);

    // 按标识查询。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 SysActor。
    SysActor findById(Long id);

    // 新增记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysActor（演员，SysActor）。返回 int。
    int add(SysActor sysActor);

    // 更新已有记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysActor（演员，SysActor）。返回 int。
    int update(SysActor sysActor);

    // 删除指定记录。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 int。
    int delete(Long id);

    // findActorById。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 SysActor。
    SysActor findActorById(Long id);

    /**
     * 根据电影id查询所有主演名称
     * @param id
     * @return
     */
    List<String> findMajorActorNames(Long id);
}
