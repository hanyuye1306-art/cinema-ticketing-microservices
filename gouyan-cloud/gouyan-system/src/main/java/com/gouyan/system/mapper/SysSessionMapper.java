/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.mapper。
 * 文件职责：数据访问接口，将方法与 MyBatis 的 SQL 映射关联。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.mapper;

import com.gouyan.system.domin.SysSession;
import com.gouyan.system.domin.vo.SysSessionVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysSessionMapper {

    /**
     * 根据条件查询
     * @param sysSessionVo
     * @return
     */
    List<SysSession> findByVo(SysSessionVo sysSessionVo);

    /**
     * 查询一个
     * @param id
     * @return
     */
    SysSession findById(Long id);

    /**
     * 查询一个，不查询相关的信息
     * @param id
     * @return
     */
    SysSession findOne(Long id);

    // findOneForUpdate。由 MyBatis 代理使用方法名查找映射语句。参数 id（标识，Long）。返回 SysSession。
    SysSession findOneForUpdate(Long id);

    /**
     * 添加
     * @param sysSession
     * @return
     */
    int add(SysSession sysSession);

    /**
     * 修改
     * @param sysSession
     * @return
     */
    int update(SysSession sysSession);

    /**
     * 删除
     * @param id
     * @return
     */
    int delete(Long id);

    /**
     * 根据影院id和电影id查询近5天上映的场次信息
     * @param cinemaId
     * @param movieId
     * @return
     */
    // 参数 cinemaId 上的 @Param。给 MyBatis 方法参数指定 XML 可引用的名字；移除后映射中同名占位符可能无法取值。
    // 参数 movieId 上的 @Param。给 MyBatis 方法参数指定 XML 可引用的名字；移除后映射中同名占位符可能无法取值。
    List<SysSession> findByCinemaAndMovie(@Param("cinemaId")Long cinemaId,@Param("movieId") Long movieId);

}
