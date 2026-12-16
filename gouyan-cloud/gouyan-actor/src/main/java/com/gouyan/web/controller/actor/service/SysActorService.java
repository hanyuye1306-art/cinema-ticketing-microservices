/*
 * 所在模块：gouyan-actor。 包：com.gouyan.web.controller.actor.service。
 * 文件职责：业务层服务，定义或组织调用方可使用的业务操作。
 */
package com.gouyan.web.controller.actor.service;

import com.gouyan.system.domin.SysActor;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysActorService {
    // 查询符合条件的记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysActor（演员，SysActor）。返回 记录集合，元素类型为 SysActor。
    List<SysActor> findAll(SysActor sysActor);

    // 按标识查询。调用方依赖此方法签名，运行时由实现提供行为。参数 id（标识，Long）。返回 SysActor。
    SysActor findById(Long id);

    // 新增记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysActor（演员，SysActor）。返回 int。
    int add(SysActor sysActor);

    // 更新已有记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysActor（演员，SysActor）。返回 int。
    int update(SysActor sysActor);

    // 删除指定记录。调用方依赖此方法签名，运行时由实现提供行为。参数 ids（ids，Long[]）。返回 int。
    int delete(Long[] ids);

    // findActorById。调用方依赖此方法签名，运行时由实现提供行为。参数 id（标识，Long）。返回 SysActor。
    SysActor findActorById(Long id);
}
