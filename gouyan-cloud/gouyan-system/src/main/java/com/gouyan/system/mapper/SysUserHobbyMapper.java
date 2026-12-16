/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.mapper;

import com.gouyan.system.domin.SysUserHobby;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysUserHobbyMapper {

    /**
     * 查询所有
     * @return
     */
    List<SysUserHobby> findAll();

    /**
     * 根据id查询
     * @param id
     * @return
     */
    SysUserHobby findById(Long id);

    /**
     * 添加用户爱好
     * @param sysUserHobby
     * @return 影响行数
     */
    int add(SysUserHobby sysUserHobby);

    /**
     * 修改用户爱好名称
     * @param sysUserHobby
     */
    int update(SysUserHobby sysUserHobby);

    /**
     * 删除指定id的用户爱好
     * @param id
     */
    int delete(Long id);

}
