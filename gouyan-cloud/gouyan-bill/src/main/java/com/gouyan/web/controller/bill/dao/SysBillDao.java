/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.dao。
 * 文件职责：数据访问对象，封装业务层访问数据库映射器的过程。
 * 阅读位置：从本类可继续追踪 SysBillMapper 的实现或映射。
 */
package com.gouyan.web.controller.bill.dao;

import com.gouyan.system.domin.SysBill;
import com.gouyan.system.mapper.SysBillMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

// 标记数据访问组件，使 Spring 扫描、注入并在已配置时转换持久层异常；移除后需通过其他方式注册。
@Repository
// public 允许其他类访问。
public class SysBillDao {
    // mapper 保存数据映射器，SysBillMapper 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysBillMapper mapper;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 mapper（数据映射器，SysBillMapper）。
    public SysBillDao(SysBillMapper mapper) {
        this.mapper = mapper;
    }

    // 查询符合条件的记录。方法中调用 mapper.findAll。参数 sysBill（订单，SysBill）。返回 记录集合，元素类型为 SysBill。
    public List<SysBill> findAll(SysBill sysBill) {
        return mapper.findAll(sysBill);
    }

    // 按标识查询。方法中调用 mapper.findById。参数 id（标识，Long）。返回 SysBill。
    public SysBill findById(Long id) {
        return mapper.findById(id);
    }

    // 新增记录。方法中调用 mapper.add。参数 sysBill（订单，SysBill）。返回 int。
    public int add(SysBill sysBill) {
        return mapper.add(sysBill);
    }

    // 更新已有记录。方法中调用 mapper.update。参数 sysBill（订单，SysBill）。返回 int。
    public int update(SysBill sysBill) {
        return mapper.update(sysBill);
    }

    // 删除指定记录。方法中调用 mapper.delete。参数 id（标识，Long）。返回 int。
    public int delete(Long id) {
        return mapper.delete(id);
    }

    // todayBoxOffice。方法中调用 mapper.todayBoxOffice。返回 Double。
    public Double todayBoxOffice() {
        return mapper.todayBoxOffice();
    }
}
