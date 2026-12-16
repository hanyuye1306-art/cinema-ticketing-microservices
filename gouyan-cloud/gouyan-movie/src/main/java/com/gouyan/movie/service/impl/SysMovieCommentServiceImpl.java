/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysMovieCommentMapper、SysMovieCommentService 的实现或映射。
 */
package com.gouyan.movie.service.impl;

import com.gouyan.system.domin.SysMovieComment;
import com.gouyan.movie.mapper.SysMovieCommentMapper;
import com.gouyan.movie.service.SysMovieCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysMovieCommentService 建立接口关系，供调用方按约定使用。
public class SysMovieCommentServiceImpl implements SysMovieCommentService {

    // sysMovieCommentMapper 保存电影评论数据映射器，SysMovieCommentMapper 类型。在 findAll、findOne、findByMovieId、findByUserId 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysMovieCommentMapper sysMovieCommentMapper;

    // 查询符合条件的记录。方法中调用 sysMovieCommentMapper.findAll。返回 记录集合，元素类型为 SysMovieComment。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysMovieComment> findAll() {
        return sysMovieCommentMapper.findAll();
    }

    // findOne。方法中调用 sysMovieCommentMapper.findOne。参数 sysMovieComment（电影评论，SysMovieComment）。返回 SysMovieComment。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysMovieComment findOne(SysMovieComment sysMovieComment) {
        return sysMovieCommentMapper.findOne(sysMovieComment);
    }

    // findByMovieId。方法中调用 sysMovieCommentMapper.findByMovieId。参数 movieId（电影标识，Long）。返回 记录集合，元素类型为 SysMovieComment。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysMovieComment> findByMovieId(Long movieId) {
        return sysMovieCommentMapper.findByMovieId(movieId);
    }

    // findByUserId。方法中调用 sysMovieCommentMapper.findByUserId。参数 userId（用户标识，Long）。返回 记录集合，元素类型为 SysMovieComment。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysMovieComment> findByUserId(Long userId) {
        return sysMovieCommentMapper.findByUserId(userId);
    }

    // 新增记录。方法中调用 sysMovieCommentMapper.add。参数 sysMovieComment（电影评论，SysMovieComment）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysMovieComment sysMovieComment) {
        return sysMovieCommentMapper.add(sysMovieComment);
    }

    // 更新已有记录。方法中调用 sysMovieCommentMapper.update。参数 sysMovieComment（电影评论，SysMovieComment）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int update(SysMovieComment sysMovieComment) {
        return sysMovieCommentMapper.update(sysMovieComment);
    }

    // 删除指定记录。方法中调用 sysMovieCommentMapper.delete。参数 pks（pks，SysMovieComment[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int delete(SysMovieComment[] pks) {
        int rows = 0;
        // for 依次遍历 pks，每轮用 pk 表示当前元素。
        for(SysMovieComment pk : pks){
            rows += sysMovieCommentMapper.delete(pk);
        }
        return rows;
    }
}
