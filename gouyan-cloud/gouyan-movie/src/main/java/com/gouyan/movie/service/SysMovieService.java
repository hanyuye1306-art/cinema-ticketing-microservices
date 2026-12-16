/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.service。
 * 文件职责：业务层服务，定义或组织调用方可使用的业务操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.movie.service;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.system.domin.SysMovie;
import com.gouyan.movie.entity.SysMovieVo;

import java.util.List;

// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface SysMovieService {

    // 查询符合条件的记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysMovieVo（电影Vo，SysMovieVo）。返回 记录集合，元素类型为 SysMovie。
    List<SysMovie> findAll(SysMovieVo sysMovieVo);

    // 按标识查询。调用方依赖此方法签名，运行时由实现提供行为。参数 id（标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    ResponseResult findById(Long id);

    // findOne。调用方依赖此方法签名，运行时由实现提供行为。参数 id（标识，Long）。返回 SysMovie。
    SysMovie findOne(Long id);

    // 新增记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysMovie（电影，SysMovie）。返回 int。
    int add(SysMovie sysMovie);

    // 更新已有记录。调用方依赖此方法签名，运行时由实现提供行为。参数 sysMovie（电影，SysMovie）。返回 int。
    int update(SysMovie sysMovie);

    // 删除指定记录。调用方依赖此方法签名，运行时由实现提供行为。参数 ids（ids，Long[]）。返回 int。
    int delete(Long[] ids);

    // findMovieById。调用方依赖此方法签名，运行时由实现提供行为。参数 id（标识，Long）。返回 SysMovie。
    SysMovie findMovieById(Long id);

    //获取单个影院上映的所有电影信息
    List<SysMovie> findByCinemaId(Long id);


    //获取各种榜单
    List<SysMovie> hotMovieList();

    // domesticBoxOfficeList。调用方依赖此方法签名，运行时由实现提供行为。返回 记录集合，元素类型为 SysMovie。
    List<SysMovie> domesticBoxOfficeList();

    // europeanAndAmericanBoxOfficeList。调用方依赖此方法签名，运行时由实现提供行为。返回 记录集合，元素类型为 SysMovie。
    List<SysMovie> europeanAndAmericanBoxOfficeList();

    // top100List。调用方依赖此方法签名，运行时由实现提供行为。返回 记录集合，元素类型为 SysMovie。
    List<SysMovie> top100List();
}
