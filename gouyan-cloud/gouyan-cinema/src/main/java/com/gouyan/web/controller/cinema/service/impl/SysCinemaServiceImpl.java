/*
 * 所在模块：gouyan-cinema。 包：com.gouyan.web.controller.cinema.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysCinemaDao、SysCinemaService 的实现或映射。
 */
package com.gouyan.web.controller.cinema.service.impl;

import com.gouyan.system.domin.SysCinema;
import com.gouyan.system.domin.vo.SysCinemaVo;
import com.gouyan.web.controller.cinema.dao.SysCinemaDao;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import com.gouyan.web.controller.cinema.service.SysCinemaService;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysCinemaService 建立接口关系，供调用方按约定使用。
public class SysCinemaServiceImpl implements SysCinemaService {
    // adminDeleteGuard 保存adminDeleteGuard，AdminDeleteGuard 类型。在 delete 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final AdminDeleteGuard adminDeleteGuard;
    // sysCinemaDao 保存影院Dao，SysCinemaDao 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysCinemaDao sysCinemaDao;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 adminDeleteGuard（adminDeleteGuard，AdminDeleteGuard），sysCinemaDao（影院Dao，SysCinemaDao）。
    public SysCinemaServiceImpl(AdminDeleteGuard adminDeleteGuard, SysCinemaDao sysCinemaDao) {
        this.adminDeleteGuard = adminDeleteGuard;
        this.sysCinemaDao = sysCinemaDao;
    }


    // 查询符合条件的记录。方法中调用 sysCinemaDao.findAll。参数 sysCinemaVo（影院Vo，SysCinemaVo）。返回 记录集合，元素类型为 SysCinema。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 查询对象同时承载影院属性与影厅类别条件。Service 将筛选条件交给 Mapper，分页由入口调用链负责。
    public List<SysCinema> findAll(SysCinemaVo sysCinemaVo) {
        return sysCinemaDao.findAll(sysCinemaVo);
    }

    // 按标识查询。方法中调用 sysCinemaDao.findById。参数 id（标识，Long）。返回 SysCinema。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 按影院主键读取基础详情。SysCinemaResult 会补充用户、品牌、区域与影厅类别关联。
    public SysCinema findById(Long id) {
        return sysCinemaDao.findById(id);
    }

    // 新增记录。方法中调用 sysCinemaDao.add。参数 sysCinema（影院，SysCinema）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 返回 Mapper 的影响行数。
    public int add(SysCinema sysCinema) {
        return sysCinemaDao.add(sysCinema);
    }

    // 更新已有记录。方法中调用 sysCinemaDao.update。参数 sysCinema（影院，SysCinema）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // XML 按 cinemaId 定位记录，并显式写入其他列。提交表单时应携带需要保留的字段值。
    public int update(SysCinema sysCinema) {
        return sysCinemaDao.update(sysCinema);
    }

    // 删除指定记录。方法中调用 adminDeleteGuard.check、sysCinemaDao.delete。参数 ids（ids，Long[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    // 删除前统一调用 AdminDeleteGuard 检查关联数据，随后逐 ID 删除并累加影响行数。
    // 异常传播到事务代理时，回滚本次批量删除。
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysCinema", ids);
        int rows = 0;
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for (Long id : ids) {
            rows += sysCinemaDao.delete(id);
        }
        return rows;
    }

    // findCinemaById。方法中调用 sysCinemaDao.findCinemaById。参数 id（标识，Long）。返回 SysCinema。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 此详情查询使用 SysCinemaMap，映射中按影院 ID 加载关联电影集合，供影院详情组装。
    public SysCinema findCinemaById(Long id) {
        return sysCinemaDao.findCinemaById(id);
    }
}
