/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.service。
 * 文件职责：业务层服务，定义或组织调用方可使用的业务操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.service;

import com.gouyan.system.domin.SysSession;
import com.gouyan.system.domin.vo.SysSessionVo;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysSessionService {

    // findByVo。调用方依赖此方法签名，运行时由实现提供行为。参数 sysSessionVo（场次Vo，SysSessionVo）。返回 记录集合，元素类型为 SysSession。
    List<SysSession> findByVo(SysSessionVo sysSessionVo);

    // 按标识查询。调用方依赖此方法签名，运行时由实现提供行为。参数 id（标识，Long）。返回 SysSession。
    SysSession findById(Long id);

    // findOne。调用方依赖此方法签名，运行时由实现提供行为。参数 id（标识，Long）。返回 SysSession。
    SysSession findOne(Long id);

    // 新增记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysSession（场次，SysSession）。返回 int。
    int add(SysSession sysSession);

    // 更新已有记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysSession（场次，SysSession）。返回 int。
    int update(SysSession sysSession);

    // 删除指定记录。调用方依赖此方法签名，运行时由实现提供行为。参数 id（标识，Long[]）。返回 int。
    int delete(Long[] id);

    // findByCinemaAndMovie。调用方依赖此方法签名，运行时由实现提供行为。参数 cinemaId（影院标识，Long），movieId（电影标识，Long）。返回 记录集合，元素类型为 SysSession。
    List<SysSession> findByCinemaAndMovie(Long cinemaId, Long movieId);

}
