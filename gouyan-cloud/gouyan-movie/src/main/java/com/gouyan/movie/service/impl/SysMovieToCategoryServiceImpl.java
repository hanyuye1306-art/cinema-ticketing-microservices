/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysMovieToCategoryMapper、SysMovieToCategoryService 的实现或映射。
 */
package com.gouyan.movie.service.impl;

import com.gouyan.system.domin.SysMovieToCategory;
import com.gouyan.movie.mapper.SysMovieToCategoryMapper;
import com.gouyan.movie.service.SysMovieToCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysMovieToCategoryService 建立接口关系，供调用方按约定使用。
public class SysMovieToCategoryServiceImpl implements SysMovieToCategoryService {

    // sysMovieToCategoryMapper 保存电影To类别数据映射器，SysMovieToCategoryMapper 类型。在 findAll、add、delete 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysMovieToCategoryMapper sysMovieToCategoryMapper;

    // 查询符合条件的记录。方法中调用 sysMovieToCategoryMapper.findAll。参数 sysMovieToCategory（电影To类别，SysMovieToCategory）。返回 记录集合，元素类型为 SysMovieToCategory。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysMovieToCategory> findAll(SysMovieToCategory sysMovieToCategory) {
        return sysMovieToCategoryMapper.findAll(sysMovieToCategory);
    }

    // 新增记录。方法中调用 sysMovieToCategoryMapper.add。参数 sysMovieToCategory（电影To类别，SysMovieToCategory）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysMovieToCategory sysMovieToCategory) {
        return sysMovieToCategoryMapper.add(sysMovieToCategory);
    }

    // 删除指定记录。方法中调用 sysMovieToCategoryMapper.delete。参数 sysMovieToCategory（电影To类别，SysMovieToCategory）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int delete(SysMovieToCategory sysMovieToCategory) {
        return sysMovieToCategoryMapper.delete(sysMovieToCategory);
    }
}
