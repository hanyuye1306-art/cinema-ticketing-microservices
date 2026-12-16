/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysActorMovieMapper、SysActorMovieService 的实现或映射。
 */
package com.gouyan.system.service.impl;

import com.gouyan.system.domin.SysActorMovie;
import com.gouyan.system.mapper.SysActorMovieMapper;
import com.gouyan.system.service.SysActorMovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysActorMovieService 建立接口关系，供调用方按约定使用。
public class SysActorMovieServiceImpl implements SysActorMovieService {

    // sysActorMovieMapper 保存演员电影数据映射器，SysActorMovieMapper 类型。在 findAll、add、delete 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysActorMovieMapper sysActorMovieMapper;

    // 查询符合条件的记录。方法中调用 sysActorMovieMapper.findAll。参数 sysActorMovie（演员电影，SysActorMovie）。返回 记录集合，元素类型为 SysActorMovie。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysActorMovie> findAll(SysActorMovie sysActorMovie) {
        return sysActorMovieMapper.findAll(sysActorMovie);
    }

    // 新增记录。方法中调用 sysActorMovieMapper.add。参数 sysActorMovie（演员电影，SysActorMovie）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysActorMovie sysActorMovie) {
        return sysActorMovieMapper.add(sysActorMovie);
    }

    // 删除指定记录。方法中调用 sysActorMovieMapper.delete。参数 sysActorMovie（演员电影，SysActorMovie）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int delete(SysActorMovie sysActorMovie) {
        return sysActorMovieMapper.delete(sysActorMovie);
    }
}
