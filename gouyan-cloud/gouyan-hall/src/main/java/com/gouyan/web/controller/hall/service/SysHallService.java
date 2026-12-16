/*
 * 所在模块：gouyan-hall。 包：com.gouyan.web.controller.hall.service。
 * 文件职责：业务层服务，定义或组织调用方可使用的业务操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.hall.service;

import com.gouyan.system.domin.SysHall;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysHallService {
    // 查询符合条件的记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysHall（影厅，SysHall）。返回 记录集合，元素类型为 SysHall。
    List<SysHall> findAll(SysHall sysHall);

    // findByCinemaIdAndHallId。调用方依赖此方法签名，运行时由实现提供行为。参数 sysHall（影厅，SysHall）。返回 SysHall。
    SysHall findByCinemaIdAndHallId(SysHall sysHall);

    // 新增记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysHall（影厅，SysHall）。返回 int。
    int add(SysHall sysHall);

    // 更新已有记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysHall（影厅，SysHall）。返回 int。
    int update(SysHall sysHall);

    // 删除指定记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysHall（影厅，SysHall[]）。返回 int。
    int delete(SysHall[] sysHall);
}
