/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth.service。
 * 文件职责：业务层服务，定义或组织调用方可使用的业务操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.auth.service;

import com.gouyan.system.domin.SysRole;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysRoleService {
    // 查询符合条件的记录。调用方依赖此方法签名，运行时由实现提供行为。返回 记录集合，元素类型为 SysRole。
    List<SysRole> findAll();

    // 按标识查询。调用方依赖此方法签名，运行时由实现提供行为。参数 id（标识，Long）。返回 SysRole。
    SysRole findById(Long id);

    // 新增记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysRole（角色，SysRole）。返回 int。
    int add(SysRole sysRole);

    // 更新已有记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysRole（角色，SysRole）。返回 int。
    int update(SysRole sysRole);

    // 删除指定记录。调用方依赖此方法签名，运行时由实现提供行为。参数 ids（ids，Long[]）。返回 int。
    int delete(Long[] ids);

    // allotRight。调用方依赖此方法签名，运行时由实现提供行为。参数 roleId（角色标识，Long），resourceIds（资源Ids，Long[]）。返回 int。
    int allotRight(Long roleId, Long[] resourceIds);
}
