/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth.dao。
 * 文件职责：数据访问对象，封装业务层访问数据库映射器的过程。
 * 阅读位置：从本类可继续追踪 SysRoleMapper 的实现或映射。
 */
package com.gouyan.web.controller.auth.dao;

import com.gouyan.system.domin.SysRole;
import com.gouyan.system.mapper.SysRoleMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

// 标记数据访问组件，使 Spring 扫描、注入并在已配置时转换持久层异常；移除后需通过其他方式注册。
@Repository
// public 允许其他类访问。
public class SysRoleDao {
    // mapper 保存数据映射器，SysRoleMapper 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysRoleMapper mapper;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 mapper（数据映射器，SysRoleMapper）。
    public SysRoleDao(SysRoleMapper mapper) {
        this.mapper = mapper;
    }

    // 查询符合条件的记录。方法中调用 mapper.findAll。返回 记录集合，元素类型为 SysRole。
    public List<SysRole> findAll() {
        return mapper.findAll();
    }

    // 按标识查询。方法中调用 mapper.findById。参数 id（标识，Long）。返回 SysRole。
    public SysRole findById(Long id) {
        return mapper.findById(id);
    }

    // 新增记录。方法中调用 mapper.add。参数 sysRole（角色，SysRole）。返回 int。
    public int add(SysRole sysRole) {
        return mapper.add(sysRole);
    }

    // 更新已有记录。方法中调用 mapper.update。参数 sysRole（角色，SysRole）。返回 int。
    public int update(SysRole sysRole) {
        return mapper.update(sysRole);
    }

    // 删除指定记录。方法中调用 mapper.delete。参数 id（标识，Long）。返回 int。
    public int delete(Long id) {
        return mapper.delete(id);
    }

    // addRight。方法中调用 mapper.addRight。参数 roleId（角色标识，Long），resourceId（资源标识，Long）。返回 int。
    public int addRight(Long roleId, Long resourceId) {
        return mapper.addRight(roleId, resourceId);
    }

    // deleteRight。方法中调用 mapper.deleteRight。参数 roleId（角色标识，Long），resourceId（资源标识，Long）。返回 int。
    public int deleteRight(Long roleId, Long resourceId) {
        return mapper.deleteRight(roleId, resourceId);
    }

    // findAllRights。方法中调用 mapper.findAllRights。参数 roleId（角色标识，Long）。返回 记录集合，元素类型为 Long。
    public List<Long> findAllRights(Long roleId) {
        return mapper.findAllRights(roleId);
    }
}
