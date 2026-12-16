/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysBillDao、SysBillService 的实现或映射。
 */
package com.gouyan.web.controller.bill.service.impl;

import com.gouyan.system.domin.SysBill;
import com.gouyan.web.controller.bill.dao.SysBillDao;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import com.gouyan.web.controller.bill.service.SysBillService;
import com.gouyan.common.exception.DataNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysBillService 建立接口关系，供调用方按约定使用。
public class SysBillServiceImpl implements SysBillService {
    // adminDeleteGuard 保存adminDeleteGuard，AdminDeleteGuard 类型。在 delete 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final AdminDeleteGuard adminDeleteGuard;
    // sysBillDao 保存订单Dao，SysBillDao 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysBillDao sysBillDao;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 adminDeleteGuard（adminDeleteGuard，AdminDeleteGuard），sysBillDao（订单Dao，SysBillDao）。
    public SysBillServiceImpl(AdminDeleteGuard adminDeleteGuard, SysBillDao sysBillDao) {
        this.adminDeleteGuard = adminDeleteGuard;
        this.sysBillDao = sysBillDao;
    }

    // 查询符合条件的记录。方法中调用 sysBillDao.findAll。参数 sysBill（订单，SysBill）。返回 记录集合，元素类型为 SysBill。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysBill> findAll(SysBill sysBill) {
        return sysBillDao.findAll(sysBill);
    }

    // 按标识查询。方法中调用 sysBillDao.findById。参数 id（标识，Long）。返回 SysBill。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysBill findById(Long id) {
        return sysBillDao.findById(id);
    }

    // 新增记录。方法中调用 sysBillDao.add。参数 sysBill（订单，SysBill）。返回 Object。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public Object add(SysBill sysBill) {
        int rows = sysBillDao.add(sysBill);
        return rows > 0 ? sysBill : rows;
    }

    // 更新已有记录。方法中调用 sysBillDao.update。参数 sysBill（订单，SysBill）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int update(SysBill sysBill) {
        return sysBillDao.update(sysBill);
    }

    // 删除指定记录。方法中调用 adminDeleteGuard.check、sysBillDao.findById、bill.getBillState、sysBillDao.delete。参数 ids（ids，Long[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysBill", ids);
        int rows = 0;
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for(Long id : ids){
            SysBill bill = sysBillDao.findById(id);
            if (bill == null) {
                continue;
            }
            // if 检查 (Boolean.TRUE.equals(bill.getBillState()))，成立时抛出异常并中断本次处理。
            if (Boolean.TRUE.equals(bill.getBillState())) {
                throw new DataNotFoundException("已支付订单不能直接删除");
            }
            rows += sysBillDao.delete(id);
        }
        return rows;
    }

    // todayBoxOffice。方法中调用 sysBillDao.todayBoxOffice。返回 Double。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public Double todayBoxOffice() {
        return sysBillDao.todayBoxOffice();
    }
}
