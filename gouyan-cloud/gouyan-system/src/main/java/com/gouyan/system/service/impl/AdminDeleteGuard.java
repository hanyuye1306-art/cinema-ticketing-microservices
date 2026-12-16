/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.service.impl。
 * 文件职责：承载 AdminDeleteGuard 相关的类型和操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.system.service.impl;

import com.gouyan.common.exception.DataNotFoundException;
import com.gouyan.system.domin.SysHall;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.util.*;

/** All names are internal constants; record IDs are bound parameters, never SQL identifiers. */
// 让 Spring 扫描并管理这个通用组件；移除后若无其他注册方式，注入它的地方可能启动失败。
@Component
// public 允许其他类访问。
public class AdminDeleteGuard {
    // jdbc 保存jdbc，JdbcTemplate 类型。在 check、checkHalls、removeRoleRights、hasSessionOrders 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final JdbcTemplate jdbc;
    // REFERENCES 保存REFERENCES，Map 键值表，两个泛型参数分别限定键和值 Map<String, String[][]>。在 check 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final Map<String, String[][]> REFERENCES = new HashMap<>();
    static {
        REFERENCES.put("sysActor", new String[][]{{"sys_actor_movie", "actor_id", "电影演员关联"}});
        REFERENCES.put("sysActorRole", new String[][]{{"sys_actor_movie", "actor_role_id", "电影演员关联"}});
        REFERENCES.put("sysCinemaArea", new String[][]{{"sys_cinema", "cinema_area_id", "影院"}});
        REFERENCES.put("sysCinemaBrand", new String[][]{{"sys_cinema", "cinema_brand_id", "影院"}});
        REFERENCES.put("sysCinema", new String[][]{{"sys_hall", "cinema_id", "影厅"}, {"sys_session", "cinema_id", "场次"}});
        REFERENCES.put("sysHallCategory", new String[][]{{"sys_hall", "hall_category_id", "影厅"}});
        REFERENCES.put("sysMovieAge", new String[][]{{"sys_movie", "movie_age_id", "电影"}});
        REFERENCES.put("sysMovieArea", new String[][]{{"sys_movie", "movie_area_id", "电影"}});
        REFERENCES.put("sysMovieCategory", new String[][]{{"sys_movie_to_category", "movie_category_id", "电影分类关联"}});
        REFERENCES.put("sysMovieRuntime", new String[][]{{"sys_session", "movie_runtime_id", "场次"}});
        REFERENCES.put("sysMovie", new String[][]{{"sys_session", "movie_id", "场次"}, {"sys_movie_comment", "movie_id", "影评"},
                {"sys_actor_movie", "movie_id", "演员关联"}, {"sys_movie_to_category", "movie_id", "电影分类关联"}});
        REFERENCES.put("sysSession", new String[][]{{"sys_bill", "session_id", "订单"}});
        REFERENCES.put("sysUser", new String[][]{{"sys_bill", "user_id", "订单"}, {"sys_cinema", "user_id", "影院负责人"}, {"sys_movie_comment", "user_id", "影评"}});
        REFERENCES.put("sysRole", new String[][]{{"sys_user", "role_id", "用户"}});
        REFERENCES.put("sysResource", new String[][]{{"sys_resource", "parent_id", "子菜单"}, {"sys_role_resource", "resource_id", "角色权限"}});
    }
    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 jdbc（jdbc，JdbcTemplate）。
    public AdminDeleteGuard(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    // check。方法中调用 jdbc.queryForObject。参数 entity（entity，String），ids（ids，Long[]）。返回 void（无结果值）。
    public void check(String entity, Long[] ids) {
        // if 检查 (ids == null || ids.length == 0)，成立时抛出异常并中断本次处理。
        if (ids == null || ids.length == 0) throw new DataNotFoundException("请先选择要删除的数据");
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for (Long id : ids) {
            // if 检查 (id == null)，成立时抛出异常并中断本次处理。
            if (id == null) throw new DataNotFoundException("删除参数不完整");
            // if 检查 ("sysRole".equals(entity) && id >= 1 && id <= 3)，成立时抛出异常并中断本次处理。
            if ("sysRole".equals(entity) && id >= 1 && id <= 3) throw new DataNotFoundException("系统内置角色不能删除");
            // for 依次遍历 REFERENCES.getOrDefault(entity, new String[0][])，每轮用 ref 表示当前元素。
            for (String[] ref : REFERENCES.getOrDefault(entity, new String[0][])) {
                Integer count = jdbc.queryForObject("select count(*) from " + ref[0] + " where " + ref[1] + " = ?", Integer.class, id);
                // if 检查 (count != null && count > 0)，成立时抛出异常并中断本次处理。
                if (count != null && count > 0) throw new DataNotFoundException("该记录仍有关联的" + ref[2] + "，请先处理关联数据");
            }
        }
    }

    // checkHalls。方法中调用 hall.getCinemaId、hall.getHallId、jdbc.queryForObject。参数 halls（halls，SysHall[]）。返回 void（无结果值）。
    public void checkHalls(SysHall[] halls) {
        // if 检查 (halls == null || halls.length == 0)，成立时抛出异常并中断本次处理。
        if (halls == null || halls.length == 0) throw new DataNotFoundException("请先选择要删除的影厅");
        // for 依次遍历 halls，每轮用 hall 表示当前元素。
        for (SysHall hall : halls) {
            // if 检查 (hall == null || hall.getCinemaId() == null || hall.getHallId() == null)，成立时抛出异常并中断本次处理。
            if (hall == null || hall.getCinemaId() == null || hall.getHallId() == null) throw new DataNotFoundException("影厅编号不完整");
            Integer count = jdbc.queryForObject("select count(*) from sys_session where cinema_id = ? and hall_id = ?",
                    Integer.class, hall.getCinemaId(), hall.getHallId());
            // if 检查 (count != null && count > 0)，成立时抛出异常并中断本次处理。
            if (count != null && count > 0) throw new DataNotFoundException("该影厅仍有关联场次，请先处理场次");
        }
    }

    // removeRoleRights。方法中调用 jdbc.update。参数 ids（ids，Long[]）。返回 void（无结果值）。
    public void removeRoleRights(Long[] ids) {
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for (Long id : ids) jdbc.update("delete from sys_role_resource where role_id = ?", id);
    }

    // hasSessionOrders。方法中调用 jdbc.queryForObject。参数 id（标识，Long）。返回 boolean。
    public boolean hasSessionOrders(Long id) {
        Integer count = jdbc.queryForObject("select count(*) from sys_bill where session_id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    // checkHallLayout。方法中调用 jdbc.queryForObject。参数 cinemaId（影院标识，Long），hallId（影厅标识，Long）。返回 void（无结果值）。
    public void checkHallLayout(Long cinemaId, Long hallId) {
        Integer count = jdbc.queryForObject("select count(*) from sys_session s where s.cinema_id = ? and s.hall_id = ? "
                + "and (s.seat_nums > 0 or exists(select 1 from sys_bill b where b.session_id = s.session_id))",
                Integer.class, cinemaId, hallId);
        // if 检查 (count != null && count > 0)，成立时抛出异常并中断本次处理。
        if (count != null && count > 0) throw new DataNotFoundException("该影厅已有订单，不能重排座位；名称和分类仍可修改");
    }
}
