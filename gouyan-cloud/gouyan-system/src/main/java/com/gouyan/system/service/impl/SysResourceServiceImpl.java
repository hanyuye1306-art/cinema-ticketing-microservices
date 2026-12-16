/*
 * 所在模块：gouyan-system。 包：com.gouyan.system.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 SysResourceMapper、SysResourceService 的实现或映射。
 */
package com.gouyan.system.service.impl;

import com.gouyan.system.domin.SysResource;
import com.gouyan.system.mapper.SysResourceMapper;
import com.gouyan.system.service.SysResourceService;
import com.gouyan.common.exception.DataNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

// Lombok 生成 log 日志字段；移除后对该字段的引用需要自行声明日志对象。
@Slf4j
// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 SysResourceService 建立接口关系，供调用方按约定使用。
public class SysResourceServiceImpl implements SysResourceService {
    // adminDeleteGuard 保存adminDeleteGuard，AdminDeleteGuard 类型。在 delete 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private AdminDeleteGuard adminDeleteGuard;


    // sysResourceMapper 保存资源数据映射器，SysResourceMapper 类型。在 findAll、findWithChildren、findAllWithAllChildren、findById 中使用。private 将访问限制在所属类内。
    // 由 Spring 按类型注入依赖。字段上用于自动赋值，构造器上用于指定注入入口；移除后字段不会通过此方式赋值，单构造器仍可由 Spring 推断。
    @Autowired
    private SysResourceMapper sysResourceMapper;

    // 查询符合条件的记录。方法中调用 sysResourceMapper.findAll。返回 记录集合，元素类型为 SysResource。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysResource> findAll() {
        return sysResourceMapper.findAll();
    }

    // findWithChildren。方法中调用 sysResourceMapper.findWithChildren。返回 记录集合，元素类型为 SysResource。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysResource> findWithChildren() {
        return sysResourceMapper.findWithChildren();
    }

    // findAllWithAllChildren。方法中调用 sysResourceMapper.findAllWithAllChildren。返回 记录集合，元素类型为 SysResource。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public List<SysResource> findAllWithAllChildren() {
        return sysResourceMapper.findAllWithAllChildren();
    }

    // 按标识查询。方法中调用 sysResourceMapper.findById。参数 id（标识，Long）。返回 SysResource。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public SysResource findById(Long id) {
        return sysResourceMapper.findById(id);
    }

    // 新增记录。方法中调用 sysResourceMapper.add。参数 sysResource（资源，SysResource）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int add(SysResource sysResource) {
        validateParent(sysResource);
        return sysResourceMapper.add(sysResource);
    }

    // 更新已有记录。方法中调用 log.debug、sysResource.toString、sysResourceMapper.update。参数 sysResource（资源，SysResource）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public int update(SysResource sysResource) {
        validateParent(sysResource);
        log.debug(sysResource.toString());
        return sysResourceMapper.update(sysResource);
    }

    // validateParent。方法中调用 resource.getParentId、resource.setParentId、resource.setLevel、resource.getId、visited.add。参数 resource（资源，SysResource）。返回 void（无结果值）。
    private void validateParent(SysResource resource) {
        Long parentId = resource.getParentId();
        if (parentId == null || parentId == 0) {
            resource.setParentId(0L);
            resource.setLevel(1);
            return;
        }
        java.util.Set<Long> visited = new java.util.HashSet<>();
        if (resource.getId() != null) visited.add(resource.getId());
        SysResource parent = null;
        Long cursor = parentId;
        // 每轮先检查 (cursor != null && cursor != 0)，条件成立时执行循环体，条件为假时退出。
        while (cursor != null && cursor != 0) {
            // if 检查 (!visited.add(cursor))，成立时抛出异常并中断本次处理。
            if (!visited.add(cursor)) throw new DataNotFoundException("菜单父级不能形成循环");
            SysResource current = findById(cursor);
            // if 检查 (current == null)，成立时抛出异常并中断本次处理。
            if (current == null) throw new DataNotFoundException("所选父级菜单不存在");
            if (parent == null) parent = current;
            cursor = current.getParentId();
        }
        resource.setLevel(parent.getLevel() + 1);
        // Reparenting a non-leaf would also require updating descendant levels.
        if (resource.getId() != null) {
            SysResource original = findById(resource.getId());
            if (original != null && !java.util.Objects.equals(original.getParentId(), parentId)
                    && findAll().stream().anyMatch(item -> resource.getId().equals(item.getParentId()))) {
                throw new DataNotFoundException("请先移动子菜单，再调整父级");
            }
        }
    }

    // 删除指定记录。方法中调用 adminDeleteGuard.check、sysResourceMapper.delete。参数 ids（ids，Long[]）。返回 int。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 通过 Spring 代理在调用边界管理数据库事务；移除后此处失去相应事务边界，回滚行为也取决于外层事务。
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysResource", ids);
        int rows = 0;
        // for 依次遍历 ids，每轮用 id 表示当前元素。
        for(Long id : ids){
            rows += sysResourceMapper.delete(id);
        }
        return rows;
    }
}
