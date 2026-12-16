/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.mapper;

import com.gouyan.system.domin.SysMovieRuntime;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysMovieRuntimeMapper {

    /**
     * 查询所有
     * @return
     */
    List<SysMovieRuntime> findAll();

    /**
     * 根据id查询
     * @param id
     * @return
     */
    SysMovieRuntime findById(Long id);

    /**
     * 添加电影播放时段
     * @param sysMovieRuntime
     * @return 影响行数
     */
    int add(SysMovieRuntime sysMovieRuntime);

    /**
     * 修改电影播放时段
     * @param sysMovieRuntime
     */
    int update(SysMovieRuntime sysMovieRuntime);

    /**
     * 删除指定id的电影播放时段
     * @param id
     */
    int delete(Long id);


}
