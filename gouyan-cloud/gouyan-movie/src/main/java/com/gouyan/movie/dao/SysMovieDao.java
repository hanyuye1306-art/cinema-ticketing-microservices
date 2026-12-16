/*
 * 所在模块：gouyan-movie。 包：com.gouyan.movie.dao。
 * 文件职责：数据访问对象，封装业务层访问数据库映射器的过程。
 * 阅读位置：从本类可继续追踪 SysMovieMapper 的实现或映射。
 */
package com.gouyan.movie.dao;

import com.gouyan.movie.mapper.SysMovieMapper;
import com.gouyan.system.domin.SysMovie;
import com.gouyan.movie.entity.SysMovieVo;
import org.springframework.stereotype.Repository;

import java.util.List;

// 标记数据访问组件，使 Spring 扫描、注入并在已配置时转换持久层异常；移除后需通过其他方式注册。
@Repository
// public 允许其他类访问。
public class SysMovieDao {
    // mapper 保存数据映射器，SysMovieMapper 类型。在 findAll、findById、findOne、add 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysMovieMapper mapper;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 mapper（数据映射器，SysMovieMapper）。
    public SysMovieDao(SysMovieMapper mapper) {
        this.mapper = mapper;
    }

    // 查询符合条件的记录。方法中调用 mapper.findAll。参数 sysMovieVo（电影Vo，SysMovieVo）。返回 记录集合，元素类型为 SysMovie。
    public List<SysMovie> findAll(SysMovieVo sysMovieVo) {
        return mapper.findAll(sysMovieVo);
    }

    // 按标识查询。方法中调用 mapper.findById。参数 id（标识，Long）。返回 SysMovie。
    public SysMovie findById(Long id) {
        return mapper.findById(id);
    }

    // findOne。方法中调用 mapper.findOne。参数 id（标识，Long）。返回 SysMovie。
    public SysMovie findOne(Long id) {
        return mapper.findOne(id);
    }

    // 新增记录。方法中调用 mapper.add。参数 sysMovie（电影，SysMovie）。返回 int。
    public int add(SysMovie sysMovie) {
        return mapper.add(sysMovie);
    }

    // 更新已有记录。方法中调用 mapper.update。参数 sysMovie（电影，SysMovie）。返回 int。
    public int update(SysMovie sysMovie) {
        return mapper.update(sysMovie);
    }

    // 删除指定记录。方法中调用 mapper.delete。参数 id（标识，Long）。返回 int。
    public int delete(Long id) {
        return mapper.delete(id);
    }

    // findMovieById。方法中调用 mapper.findMovieById。参数 id（标识，Long）。返回 SysMovie。
    public SysMovie findMovieById(Long id) {
        return mapper.findMovieById(id);
    }

    // findByCinemaId。方法中调用 mapper.findByCinemaId。参数 id（标识，Long）。返回 记录集合，元素类型为 SysMovie。
    public List<SysMovie> findByCinemaId(Long id) {
        return mapper.findByCinemaId(id);
    }

    // hotMovieList。方法中调用 mapper.hotMovieList。返回 记录集合，元素类型为 SysMovie。
    public List<SysMovie> hotMovieList() {
        return mapper.hotMovieList();
    }

    // domesticBoxOfficeList。方法中调用 mapper.domesticBoxOfficeList。返回 记录集合，元素类型为 SysMovie。
    public List<SysMovie> domesticBoxOfficeList() {
        return mapper.domesticBoxOfficeList();
    }

    // europeanAndAmericanBoxOfficeList。方法中调用 mapper.europeanAndAmericanBoxOfficeList。返回 记录集合，元素类型为 SysMovie。
    public List<SysMovie> europeanAndAmericanBoxOfficeList() {
        return mapper.europeanAndAmericanBoxOfficeList();
    }

    // top100List。方法中调用 mapper.top100List。返回 记录集合，元素类型为 SysMovie。
    public List<SysMovie> top100List() {
        return mapper.top100List();
    }
}
