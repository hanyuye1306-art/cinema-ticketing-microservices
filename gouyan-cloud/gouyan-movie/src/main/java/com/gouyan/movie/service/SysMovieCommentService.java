/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.service。
 * 文件职责：业务层服务，定义或组织调用方可使用的业务操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.movie.service;

import com.gouyan.system.domin.SysMovieComment;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysMovieCommentService {

    // 查询符合条件的记录。调用方依赖此方法签名，运行时由实现提供行为。返回 记录集合，元素类型为 SysMovieComment。
    List<SysMovieComment> findAll();

    // findOne。调用方依赖此方法签名，运行时由实现提供行为。参数 sysMovieComment（电影评论，SysMovieComment）。返回 SysMovieComment。
    SysMovieComment findOne(SysMovieComment sysMovieComment);

    // findByMovieId。调用方依赖此方法签名，运行时由实现提供行为。参数 movieId（电影标识，Long）。返回 记录集合，元素类型为 SysMovieComment。
    List<SysMovieComment> findByMovieId(Long movieId);

    // findByUserId。调用方依赖此方法签名，运行时由实现提供行为。参数 userId（用户标识，Long）。返回 记录集合，元素类型为 SysMovieComment。
    List<SysMovieComment> findByUserId(Long userId);

    // 新增记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysMovieComment（电影评论，SysMovieComment）。返回 int。
    int add(SysMovieComment sysMovieComment);

    // 更新已有记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysMovieComment（电影评论，SysMovieComment）。返回 int。
    int update(SysMovieComment sysMovieComment);

    // 删除指定记录。调用方依赖此方法签名，运行时由实现提供行为。参数 pks（pks，SysMovieComment[]）。返回 int。
    int delete(SysMovieComment[] pks);

}
