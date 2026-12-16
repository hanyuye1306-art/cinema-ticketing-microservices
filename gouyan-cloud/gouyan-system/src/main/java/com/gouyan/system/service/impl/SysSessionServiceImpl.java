/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysSessionMapper、SysSessionService 的实现或映射。
 */
package com.gouyan.system.service.impl;

import com.gouyan.system.domin.SysSession;
import com.gouyan.system.domin.vo.SysSessionVo;
import com.gouyan.system.mapper.SysSessionMapper;
import com.gouyan.system.service.SysSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import com.gouyan.common.exception.DataNotFoundException;
import org.springframework.transaction.annotation.Transactional;

// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysSessionService 建立接口关系，供调用方按约定使用。
public class SysSessionServiceImpl implements SysSessionService {
    // adminDeleteGuard 保存adminDeleteGuard，AdminDeleteGuard 类型。在 update、delete 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private AdminDeleteGuard adminDeleteGuard;


    // sysSessionMapper 保存场次数据映射器，SysSessionMapper 类型。在 findByVo、findById、findOne、add 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysSessionMapper sysSessionMapper;

    // findByVo。方法中调用 sysSessionMapper.findByVo。参数 sysSessionVo（场次Vo，SysSessionVo）。返回 记录集合，元素类型为 SysSession。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysSession> findByVo(SysSessionVo sysSessionVo) {
        return sysSessionMapper.findByVo(sysSessionVo);
    }

    // 按标识查询。方法中调用 sysSessionMapper.findById。参数 id（标识，Long）。返回 SysSession。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysSession findById(Long id) {
        return sysSessionMapper.findById(id);
    }

    // findOne。方法中调用 sysSessionMapper.findOne。参数 id（标识，Long）。返回 SysSession。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysSession findOne(Long id){
        return sysSessionMapper.findOne(id);
    }

    // 新增记录。方法中调用 sysSessionMapper.add。参数 sysSession（场次，SysSession）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysSession sysSession) {
        return sysSessionMapper.add(sysSession);
    }

    // 更新已有记录。方法中调用 sysSessionMapper.findOne、sysSession.getSessionId、adminDeleteGuard.hasSessionOrders、original.getCinemaId、sysSession.getCinemaId。参数 sysSession（场次，SysSession）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int update(SysSession sysSession) {
        SysSession original = sysSessionMapper.findOne(sysSession.getSessionId());
        // if 检查 (original == null)，成立时抛出异常并中断本次处理。
        if (original == null) throw new DataNotFoundException("场次不存在");
        if (adminDeleteGuard.hasSessionOrders(sysSession.getSessionId())) {
            if (!Objects.equals(original.getCinemaId(), sysSession.getCinemaId())
                    || !Objects.equals(original.getHallId(), sysSession.getHallId())
                    || !Objects.equals(original.getMovieId(), sysSession.getMovieId())) {
                throw new DataNotFoundException("场次已有订单，不能更换影院、影厅或电影");
            }
            sysSession.setSessionSeats(original.getSessionSeats());
            sysSession.setSeatNums(original.getSeatNums());
        }
        return sysSessionMapper.update(sysSession);
    }

    // 删除指定记录。方法中调用 adminDeleteGuard.check、sysSessionMapper.delete。参数 ids（ids，Long[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysSession", ids);
        int rows = 0;
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for(Long id : ids){
            rows += sysSessionMapper.delete(id);
        }
        return rows;
    }

    // findByCinemaAndMovie。方法中调用 sysSessionMapper.findByCinemaAndMovie。参数 cinemaId（影院标识，Long），movieId（电影标识，Long）。返回 记录集合，元素类型为 SysSession。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysSession> findByCinemaAndMovie(Long cinemaId, Long movieId) {
        return sysSessionMapper.findByCinemaAndMovie(cinemaId, movieId);
    }
}
