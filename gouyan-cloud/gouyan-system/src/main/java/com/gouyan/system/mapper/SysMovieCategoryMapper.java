/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.mapper;

import com.gouyan.system.domin.SysMovieCategory;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysMovieCategoryMapper {

    /**
     * 查询所有电影分类
     * @return
     */
    List<SysMovieCategory> findAll();

    /**
     * 根据id查询电影分类
     * @param id
     * @return
     */
    SysMovieCategory findById(Long id);

    /**
     * 根据电影id查询所属的全部类别
     * @param id
     * @return
     */
    List<SysMovieCategory> findByMovieId(Long id);

    /**
     * 添加一个电影分类
     * @param sysMovieCategory
     * @return
     */
    int add(SysMovieCategory sysMovieCategory);

    /**
     * 更新电影分类信息
     * @param sysMovieCategory
     * @return
     */
    int update(SysMovieCategory sysMovieCategory);

    /**
     * 根据id删除电影分类
     * @param id
     * @return
     */
    int delete(Long id);
}
