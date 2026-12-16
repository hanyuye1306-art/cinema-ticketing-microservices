/*
 * 所在模块：gouyan-hall。 包：com.gouyan.web.controller.hall.dao。
 * 文件职责：数据访问对象，封装业务层访问数据库映射器的过程。
 * 阅读位置：从本类可继续追踪 SysHallMapper 的实现或映射。
 */
package com.gouyan.web.controller.hall.dao;

import com.gouyan.system.domin.SysHall;
import com.gouyan.system.mapper.SysHallMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

// 标记数据访问组件，使 Spring 扫描、注入并在已配置时转换持久层异常；移除后需通过其他方式注册。
@Repository
// public 允许其他类访问。
public class SysHallDao {
    // mapper 保存数据映射器，SysHallMapper 类型。在 findAll、findByCinemaIdAndHallId、add、update 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysHallMapper mapper;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 mapper（数据映射器，SysHallMapper）。
    public SysHallDao(SysHallMapper mapper) {
        this.mapper = mapper;
    }

    // 查询符合条件的记录。方法中调用 mapper.findAll。参数 sysHall（影厅，SysHall）。返回 记录集合，元素类型为 SysHall。
    public List<SysHall> findAll(SysHall sysHall) {
        return mapper.findAll(sysHall);
    }

    // findByCinemaIdAndHallId。方法中调用 mapper.findByCinemaIdAndHallId。参数 sysHall（影厅，SysHall）。返回 SysHall。
    public SysHall findByCinemaIdAndHallId(SysHall sysHall) {
        return mapper.findByCinemaIdAndHallId(sysHall);
    }

    // 新增记录。方法中调用 mapper.add。参数 sysHall（影厅，SysHall）。返回 int。
    public int add(SysHall sysHall) {
        return mapper.add(sysHall);
    }

    // 更新已有记录。方法中调用 mapper.update。参数 sysHall（影厅，SysHall）。返回 int。
    public int update(SysHall sysHall) {
        return mapper.update(sysHall);
    }

    // 删除指定记录。方法中调用 mapper.delete。参数 sysHall（影厅，SysHall）。返回 int。
    public int delete(SysHall sysHall) {
        return mapper.delete(sysHall);
    }
}
