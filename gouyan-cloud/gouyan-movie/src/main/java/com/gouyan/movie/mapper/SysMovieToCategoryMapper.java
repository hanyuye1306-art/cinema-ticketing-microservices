/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.movie.mapper;

import com.gouyan.system.domin.SysMovieToCategory;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysMovieToCategoryMapper {

    // 查询符合条件的记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysMovieToCategory（电影To类别，SysMovieToCategory）。返回 记录集合，元素类型为 SysMovieToCategory。
    List<SysMovieToCategory> findAll(SysMovieToCategory sysMovieToCategory);

    // 新增记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysMovieToCategory（电影To类别，SysMovieToCategory）。返回 int。
    int add(SysMovieToCategory sysMovieToCategory);

    // 删除指定记录。由 MyBatis 代理使用方法名查找映射语句。参数 sysMovieToCategory（电影To类别，SysMovieToCategory）。返回 int。
    int delete(SysMovieToCategory sysMovieToCategory);

}
