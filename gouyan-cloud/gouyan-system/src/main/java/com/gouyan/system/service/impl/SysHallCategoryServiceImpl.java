/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysHallCategoryMapper、SysHallCategoryService 的实现或映射。
 */
package com.gouyan.system.service.impl;

import com.gouyan.system.domin.SysHallCategory;
import com.gouyan.system.mapper.SysHallCategoryMapper;
import com.gouyan.system.service.SysHallCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysHallCategoryService 建立接口关系，供调用方按约定使用。
public class SysHallCategoryServiceImpl implements SysHallCategoryService {
    // adminDeleteGuard 保存adminDeleteGuard，AdminDeleteGuard 类型。在 delete 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private AdminDeleteGuard adminDeleteGuard;


    // sysHallCategoryMapper 保存影厅类别数据映射器，SysHallCategoryMapper 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysHallCategoryMapper sysHallCategoryMapper;

    // 查询符合条件的记录。方法中调用 sysHallCategoryMapper.findAll。返回 记录集合，元素类型为 SysHallCategory。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysHallCategory> findAll() {
        return sysHallCategoryMapper.findAll();
    }

    // 按标识查询。方法中调用 sysHallCategoryMapper.findById。参数 id（标识，Long）。返回 SysHallCategory。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysHallCategory findById(Long id) {
        return sysHallCategoryMapper.findById(id);
    }

    // 新增记录。方法中调用 sysHallCategoryMapper.add。参数 sysHallCategory（影厅类别，SysHallCategory）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysHallCategory sysHallCategory) {
        return sysHallCategoryMapper.add(sysHallCategory);
    }

    // 更新已有记录。方法中调用 sysHallCategoryMapper.update。参数 sysHallCategory（影厅类别，SysHallCategory）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int update(SysHallCategory sysHallCategory) {
        return sysHallCategoryMapper.update(sysHallCategory);
    }

    // 删除指定记录。方法中调用 adminDeleteGuard.check、sysHallCategoryMapper.delete。参数 ids（ids，Long[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysHallCategory", ids);
        int rows = 0;
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for (Long id : ids) {
            rows += sysHallCategoryMapper.delete(id);
        }
        return rows;
    }
}
