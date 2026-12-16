/*
 * 所在模块：gouyan-cinema。 包：com.gouyan.web.controller.cinema.dao。
 * 文件职责：数据访问对象，封装业务层访问数据库映射器的过程。
 * 阅读位置：从本类可继续追踪 SysCinemaMapper 的实现或映射。
 */
package com.gouyan.web.controller.cinema.dao;

import com.gouyan.system.domin.SysCinema;
import com.gouyan.system.domin.vo.SysCinemaVo;
import com.gouyan.system.mapper.SysCinemaMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

// 标记数据访问组件，使 Spring 扫描、注入并在已配置时转换持久层异常；移除后需通过其他方式注册。
@Repository
// public 允许其他类访问。
public class SysCinemaDao {
    // mapper 保存数据映射器，SysCinemaMapper 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysCinemaMapper mapper;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 mapper（数据映射器，SysCinemaMapper）。
    public SysCinemaDao(SysCinemaMapper mapper) {
        this.mapper = mapper;
    }

    // 查询符合条件的记录。方法中调用 mapper.findAll。参数 sysCinemaVo（影院Vo，SysCinemaVo）。返回 记录集合，元素类型为 SysCinema。
    public List<SysCinema> findAll(SysCinemaVo sysCinemaVo) {
        return mapper.findAll(sysCinemaVo);
    }

    // 按标识查询。方法中调用 mapper.findById。参数 id（标识，Long）。返回 SysCinema。
    public SysCinema findById(Long id) {
        return mapper.findById(id);
    }

    // 新增记录。方法中调用 mapper.add。参数 sysCinema（影院，SysCinema）。返回 int。
    public int add(SysCinema sysCinema) {
        return mapper.add(sysCinema);
    }

    // 更新已有记录。方法中调用 mapper.update。参数 sysCinema（影院，SysCinema）。返回 int。
    public int update(SysCinema sysCinema) {
        return mapper.update(sysCinema);
    }

    // 删除指定记录。方法中调用 mapper.delete。参数 id（标识，Long）。返回 int。
    public int delete(Long id) {
        return mapper.delete(id);
    }

    // findCinemaById。方法中调用 mapper.findCinemaById。参数 id（标识，Long）。返回 SysCinema。
    public SysCinema findCinemaById(Long id) {
        return mapper.findCinemaById(id);
    }
}
