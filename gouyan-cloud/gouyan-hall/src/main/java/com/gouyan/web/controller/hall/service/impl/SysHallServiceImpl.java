/*
 * 所在模块：gouyan-hall。 包：com.gouyan.web.controller.hall.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysHallDao、SysHallService 的实现或映射。
 */
package com.gouyan.web.controller.hall.service.impl;

import com.gouyan.system.domin.SysHall;
import com.gouyan.web.controller.hall.dao.SysHallDao;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import com.gouyan.web.controller.hall.service.SysHallService;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;


// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysHallService 建立接口关系，供调用方按约定使用。
public class SysHallServiceImpl implements SysHallService {
    // adminDeleteGuard 保存adminDeleteGuard，AdminDeleteGuard 类型。在 delete 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final AdminDeleteGuard adminDeleteGuard;
    // sysHallDao 保存影厅Dao，SysHallDao 类型。在 findAll、findByCinemaIdAndHallId、add、update 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysHallDao sysHallDao;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 adminDeleteGuard（adminDeleteGuard，AdminDeleteGuard），sysHallDao（影厅Dao，SysHallDao）。
    public SysHallServiceImpl(AdminDeleteGuard adminDeleteGuard, SysHallDao sysHallDao) {
        this.adminDeleteGuard = adminDeleteGuard;
        this.sysHallDao = sysHallDao;
    }

    // 查询符合条件的记录。方法中调用 sysHallDao.findAll。参数 sysHall（影厅，SysHall）。返回 记录集合，元素类型为 SysHall。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysHall> findAll(SysHall sysHall) {
        return sysHallDao.findAll(sysHall);
    }

    // findByCinemaIdAndHallId。方法中调用 sysHallDao.findByCinemaIdAndHallId。参数 sysHall（影厅，SysHall）。返回 SysHall。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysHall findByCinemaIdAndHallId(SysHall sysHall) {
        return sysHallDao.findByCinemaIdAndHallId(sysHall);
    }

    // 新增记录。方法中调用 sysHallDao.add。参数 sysHall（影厅，SysHall）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysHall sysHall) {
        return sysHallDao.add(sysHall);
    }

    // 更新已有记录。方法中调用 sysHallDao.update。参数 sysHall（影厅，SysHall）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int update(SysHall sysHall) {
        return sysHallDao.update(sysHall);
    }

    // 删除指定记录。方法中调用 adminDeleteGuard.checkHalls、sysHallDao.delete。参数 sysHalls（sysHalls，SysHall[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public int delete(SysHall[] sysHalls) {
        adminDeleteGuard.checkHalls(sysHalls);
        int rows = 0;
        // for 依次遍历 sysHalls，每轮用 sysHall 表示当前元素。
        for (SysHall sysHall : sysHalls) {
            rows += sysHallDao.delete(sysHall);
        }
        return rows;
    }
}
