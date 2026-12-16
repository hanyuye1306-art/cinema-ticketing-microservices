/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.mapper;

import com.gouyan.system.domin.SysMovie;

import java.util.List;

/** Movie statements used by session/cinema result maps and the payment transaction. */
// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SharedMovieMapper {
    // 按标识查询。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 SysMovie。
    SysMovie findById(Long id);

    // findOne。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 SysMovie。
    SysMovie findOne(Long id);

    // 更新已有记录。由 MyBatis 代理使用方法名查找映射语句。参数 movie（电影，SysMovie）。返回 int。
    int update(SysMovie movie);

    // findByCinemaId。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 记录集合，元素类型为 SysMovie。
    List<SysMovie> findByCinemaId(Long id);
}
