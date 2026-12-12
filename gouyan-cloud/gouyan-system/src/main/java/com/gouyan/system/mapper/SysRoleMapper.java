package com.gouyan.system.mapper;

import com.gouyan.system.domin.SysResource;
import com.gouyan.system.domin.SysRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysRoleMapper {

    List<SysRole> findAll();

    SysRole findById(Long id);
    List<SysResource> findByRoleId(Long id);

    int add(SysRole sysRole);

    int update(SysRole sysRole);

    int delete(Long id);

    //给当前角色分配权限
    int addRight(@Param("roleId") Long roleId, @Param("resourceId") Long resourceId);

    int deleteRight(@Param("roleId") Long roleId, @Param("resourceId") Long resourceId);

    //查询指定角色的所有三级权限id
    List<Long> findAllRights(Long roleId);

}
