/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysMovieDao、SysMovieService 的实现或映射。
 */
package com.gouyan.movie.service.impl;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.system.domin.SysMovie;
import com.netflix.hystrix.contrib.javanica.annotation.HystrixCommand;
import lombok.extern.slf4j.Slf4j;
import com.gouyan.movie.entity.SysMovieVo;
import com.gouyan.movie.dao.SysMovieDao;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import com.gouyan.movie.service.SysMovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

// Lombok 生成 log 日志字段；移除后对该字段的引用需要自行声明日志对象。
@Slf4j
// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysMovieService 建立接口关系，供调用方按约定使用。
public class SysMovieServiceImpl implements SysMovieService {
    // adminDeleteGuard 保存adminDeleteGuard，AdminDeleteGuard 类型。在 delete 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private AdminDeleteGuard adminDeleteGuard;


    // sysMovieDao 保存电影Dao，SysMovieDao 类型。在 findAll、findById、findOne、add 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysMovieDao sysMovieDao;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 sysMovieDao（电影Dao，SysMovieDao）。
    public SysMovieServiceImpl(SysMovieDao sysMovieDao) {
        this.sysMovieDao = sysMovieDao;
    }

    // 查询符合条件的记录。方法中调用 sysMovieDao.findAll。参数 sysMovieVo（电影Vo，SysMovieVo）。返回 记录集合，元素类型为 SysMovie。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysMovie> findAll(SysMovieVo sysMovieVo) {
        return sysMovieDao.findAll(sysMovieVo);
    }

    // 按标识查询。方法中调用 sysMovieDao.findById。参数 id（标识，Long）。返回 统一 HTTP 响应 ResponseResult。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 让 Spring 代理经 Hystrix 执行方法。commandKey 用于独立统计与配置，fallbackMethod 指定失败或断路时的回退；移除后直接执行普通方法。
    @HystrixCommand(commandKey = "movieFindById", fallbackMethod = "findByIdFallback")
    public ResponseResult findById(Long id) {
        // DAO 负责转接 Mapper，MyBatis 根据 XML 读取电影并映射成 SysMovie；成功响应把它放入 data。
        return ResponseResult.success(sysMovieDao.findById(id));
    }

    // findByIdFallback。方法中调用 log.warn。参数 id（标识，Long），cause（cause，Throwable）。返回 统一 HTTP 响应 ResponseResult。
    public ResponseResult findByIdFallback(Long id, Throwable cause) {
        // 这是电影服务自身的查询保护，与账单侧的 billMovieQuery 独立统计；查询出错时返回业务码 503 的响应。
        log.warn("电影详情查询降级，movieId={}", id, cause);
        return ResponseResult.error(503, "电影服务暂时不可用");
    }

    // findOne。方法中调用 sysMovieDao.findOne。参数 id（标识，Long）。返回 SysMovie。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysMovie findOne(Long id) {
        return sysMovieDao.findOne(id);
    }

    // 新增记录。方法中调用 sysMovie.getMovieScore、sysMovie.setMovieScore、sysMovie.getMovieBoxOffice、sysMovie.setMovieBoxOffice、sysMovie.getMovieRateNum。参数 sysMovie（电影，SysMovie）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysMovie sysMovie) {
        if (sysMovie.getMovieScore() == null) sysMovie.setMovieScore(0.0);
        if (sysMovie.getMovieBoxOffice() == null) sysMovie.setMovieBoxOffice(0.0);
        if (sysMovie.getMovieRateNum() == null) sysMovie.setMovieRateNum(0);
        return sysMovieDao.add(sysMovie);
    }

    // 更新已有记录。方法中调用 sysMovieDao.update。参数 sysMovie（电影，SysMovie）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int update(SysMovie sysMovie) {
        return sysMovieDao.update(sysMovie);
    }

    // 删除指定记录。方法中调用 adminDeleteGuard.check、sysMovieDao.delete。参数 ids（ids，Long[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysMovie", ids);
        int rows = 0;
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for(Long id : ids){
            rows += sysMovieDao.delete(id);
        }
        return rows;
    }

    // findMovieById。方法中调用 sysMovieDao.findMovieById。参数 id（标识，Long）。返回 SysMovie。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysMovie findMovieById(Long id) {
        return sysMovieDao.findMovieById(id);
    }

    // findByCinemaId。方法中调用 sysMovieDao.findByCinemaId。参数 id（标识，Long）。返回 记录集合，元素类型为 SysMovie。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysMovie> findByCinemaId(Long id) {
        return sysMovieDao.findByCinemaId(id);
    }

    /**
     * 热映口碑榜 昨日热映的电影里，按评分取前10
     * @return
     */
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysMovie> hotMovieList() {
        return sysMovieDao.hotMovieList();
    }

    /**
     * 国内票房榜 已上映的国内电影里，按票房取前10 国内电影 areaid = 1、5、6
     * @return
     */
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysMovie> domesticBoxOfficeList() {
        return sysMovieDao.domesticBoxOfficeList();
    }

    /**
     * 欧美票房榜 已上映的欧美电影里，按票房取前10 欧美电影 areaid = 2、9、10、11、12、13、14
     * @return
     */
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysMovie> europeanAndAmericanBoxOfficeList() {
        return sysMovieDao.europeanAndAmericanBoxOfficeList();
    }

    /**
     * top100榜 所有已上映影片按评分、评分人数取前100
     * @return
     */
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysMovie> top100List() {
        return sysMovieDao.top100List();
    }
}
