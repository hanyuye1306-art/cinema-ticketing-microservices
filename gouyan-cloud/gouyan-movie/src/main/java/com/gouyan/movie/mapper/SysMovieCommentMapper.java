/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.movie.mapper;

import com.gouyan.system.domin.SysMovieComment;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysMovieCommentMapper {

    /**
     * 查询所有
     * @return
     */
    List<SysMovieComment> findAll();

    /**
     * 查询一个
     * @param sysMovieComment 包含电影、用户、时间的实体类
     * @return
     */
    SysMovieComment findOne(SysMovieComment sysMovieComment);

    /**
     * 根据电影id查询
     * @param movieId
     * @return
     */
    List<SysMovieComment> findByMovieId(Long movieId);

    /**
     * 根据用户id查询
     * @param userId
     * @return
     */
    List<SysMovieComment> findByUserId(Long userId);

    /**
     * 添加
     * @param sysMovieComment
     * @return 影响行数
     */
    int add(SysMovieComment sysMovieComment);

    /**
     * 修改
     * @param sysMovieComment
     */
    int update(SysMovieComment sysMovieComment);

    /**
     * 删除，只需要movieId,userId,commentTime
     * @param sysMovieComment
     * @return
     */
    int delete(SysMovieComment sysMovieComment);

}
