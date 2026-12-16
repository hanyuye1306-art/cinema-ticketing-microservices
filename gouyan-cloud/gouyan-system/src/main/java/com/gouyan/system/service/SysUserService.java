/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.service。
 * 文件职责：业务层服务，定义或组织调用方可使用的业务操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.service;

import com.gouyan.system.domin.LoginUser;
import com.gouyan.system.domin.SysUser;
import com.gouyan.system.domin.vo.SysUserVo;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysUserService {
    // 查询符合条件的记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysUser（用户，SysUser）。返回 记录集合，元素类型为 SysUser。
    List<SysUser> findAll(SysUser sysUser);

    // 按标识查询。调用方依赖此方法签名，运行时由实现提供行为。参数 id（标识，Long）。返回 SysUser。
    SysUser findById(Long id);

    // 按名称查询。调用方依赖此方法签名，运行时由实现提供行为。参数 userName（用户名称，String）。返回 SysUser。
    SysUser findByName(String userName);

    // 新增记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysUser（用户，SysUser）。返回 int。
    int add(SysUser sysUser);

    // 更新已有记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysUser（用户，SysUser）。返回 int。
    int update(SysUser sysUser);

    // 删除指定记录。调用方依赖此方法签名，运行时由实现提供行为。参数 ids（ids，Long[]）。返回 int。
    int delete(Long[] ids);

    // 处理登录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysUserVo（用户Vo，SysUserVo）。返回 LoginUser。
    LoginUser login(SysUserVo sysUserVo);

    // findLoginUser。调用方依赖此方法签名，运行时由实现提供行为。参数 sysUserVo（用户Vo，SysUserVo）。返回 LoginUser。
    LoginUser findLoginUser(SysUserVo sysUserVo);

    // isUserNameUnique。调用方依赖此方法签名，运行时由实现提供行为。参数 userName（用户名称，String），userId（用户标识，Long）。返回 boolean。
    boolean isUserNameUnique(String userName, Long userId);
}
