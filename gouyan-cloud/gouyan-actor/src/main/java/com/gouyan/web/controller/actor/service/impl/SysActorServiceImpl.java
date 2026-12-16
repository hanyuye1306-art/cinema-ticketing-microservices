/*
 * 所在模块：gouyan-actor。 包：com.gouyan.web.controller.actor.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysActorDao、SysActorService 的实现或映射。
 */
package com.gouyan.web.controller.actor.service.impl;

import com.gouyan.system.domin.SysActor;
import com.gouyan.web.controller.actor.dao.SysActorDao;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import com.gouyan.web.controller.actor.service.SysActorService;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;


// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysActorService 建立接口关系，供调用方按约定使用。
public class SysActorServiceImpl implements SysActorService {
    // adminDeleteGuard 保存adminDeleteGuard，AdminDeleteGuard 类型。在 delete 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final AdminDeleteGuard adminDeleteGuard;
    // sysActorDao 保存演员Dao，SysActorDao 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysActorDao sysActorDao;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 adminDeleteGuard（adminDeleteGuard，AdminDeleteGuard），sysActorDao（演员Dao，SysActorDao）。
    public SysActorServiceImpl(AdminDeleteGuard adminDeleteGuard, SysActorDao sysActorDao) {
        this.adminDeleteGuard = adminDeleteGuard;
        this.sysActorDao = sysActorDao;
    }

    // 查询符合条件的记录。方法中调用 sysActorDao.findAll。参数 sysActor（演员，SysActor）。返回 记录集合，元素类型为 SysActor。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysActor> findAll(SysActor sysActor) {
        return sysActorDao.findAll(sysActor);
    }

    // 按标识查询。方法中调用 sysActorDao.findById。参数 id（标识，Long）。返回 SysActor。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysActor findById(Long id) {
        return sysActorDao.findById(id);
    }

    // 新增记录。方法中调用 sysActorDao.add。参数 sysActor（演员，SysActor）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysActor sysActor) {
        return sysActorDao.add(sysActor);
    }

    // 更新已有记录。方法中调用 sysActorDao.update。参数 sysActor（演员，SysActor）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int update(SysActor sysActor) {
        return sysActorDao.update(sysActor);
    }

    // 删除指定记录。方法中调用 adminDeleteGuard.check、sysActorDao.delete。参数 ids（ids，Long[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysActor", ids);
        int rows = 0;
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for (Long id : ids) {
            rows += sysActorDao.delete(id);
        }
        return rows;
    }

    // findActorById。方法中调用 sysActorDao.findActorById。参数 id（标识，Long）。返回 SysActor。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysActor findActorById(Long id) {
        return sysActorDao.findActorById(id);
    }
}
