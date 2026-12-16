/*
 * 所在模块：gouyan-auth。 包：com.gouyan.web.controller.auth.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysRoleDao、SysRoleService 的实现或映射。
 */
package com.gouyan.web.controller.auth.service.impl;

import com.gouyan.system.domin.SysRole;
import com.gouyan.web.controller.auth.dao.SysRoleDao;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import com.gouyan.web.controller.auth.service.SysRoleService;
import com.gouyan.common.exception.DataNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysRoleService 建立接口关系，供调用方按约定使用。
public class SysRoleServiceImpl implements SysRoleService {
    // adminDeleteGuard 保存adminDeleteGuard，AdminDeleteGuard 类型。在 delete 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final AdminDeleteGuard adminDeleteGuard;
    // sysRoleDao 保存角色Dao，SysRoleDao 类型。在 findAll、findById、add、update 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final SysRoleDao sysRoleDao;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 adminDeleteGuard（adminDeleteGuard，AdminDeleteGuard），sysRoleDao（角色Dao，SysRoleDao）。
    public SysRoleServiceImpl(AdminDeleteGuard adminDeleteGuard, SysRoleDao sysRoleDao) {
        this.adminDeleteGuard = adminDeleteGuard;
        this.sysRoleDao = sysRoleDao;
    }

    // 查询符合条件的记录。方法中调用 sysRoleDao.findAll。返回 记录集合，元素类型为 SysRole。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysRole> findAll() {
        return sysRoleDao.findAll();
    }

    // 按标识查询。方法中调用 sysRoleDao.findById。参数 id（标识，Long）。返回 SysRole。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysRole findById(Long id) {
        return sysRoleDao.findById(id);
    }

    // 新增记录。方法中调用 sysRoleDao.add。参数 sysRole（角色，SysRole）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysRole sysRole) {
        return sysRoleDao.add(sysRole);
    }

    // 更新已有记录。方法中调用 sysRoleDao.update。参数 sysRole（角色，SysRole）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int update(SysRole sysRole) {
        return sysRoleDao.update(sysRole);
    }

    // 删除指定记录。方法中调用 adminDeleteGuard.check、adminDeleteGuard.removeRoleRights、sysRoleDao.delete。参数 ids（ids，Long[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysRole", ids);
        adminDeleteGuard.removeRoleRights(ids);
        int rows = 0;
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for(Long id : ids){
            rows += sysRoleDao.delete(id);
        }
        return rows;
    }

    // allotRight。方法中调用 sysRoleDao.findById、sysRoleDao.findAllRights、originResources.contains、originResources.remove、sysRoleDao.addRight。参数 roleId（角色标识，Long），keys（keys，Long[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public int allotRight(Long roleId, Long[] keys) {
        // if 检查 (sysRoleDao.findById(roleId) == null || keys == null)，成立时抛出异常并中断本次处理。
        if (sysRoleDao.findById(roleId) == null || keys == null) {
            throw new DataNotFoundException("角色不存在或权限参数无效");
        }
        int rows = 0;
        HashSet<Long> originResources = new HashSet<>(sysRoleDao.findAllRights(roleId));

        // for 依次遍历 keys，每轮用 id 表示当前元素。
        for(Long id : keys){
            if(originResources.contains(id)){
                originResources.remove(id);
            }else{
                rows += sysRoleDao.addRight(roleId, id);
            }
        }
        // for 依次遍历 originResources，每轮用 id 表示当前元素。
        for(Long id : originResources){
            rows += sysRoleDao.deleteRight(roleId, id);
        }
        return rows == 0 ? 1 : rows;
    }
}
