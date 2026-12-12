package com.gouyan.web.controller.auth.dao;

import com.gouyan.system.domin.SysRole;
import com.gouyan.system.mapper.SysRoleMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysRoleDao {
    private final SysRoleMapper mapper;

    public SysRoleDao(SysRoleMapper mapper) {
        this.mapper = mapper;
    }

    public List<SysRole> findAll() {
        return mapper.findAll();
    }

    public SysRole findById(Long id) {
        return mapper.findById(id);
    }

    public int add(SysRole sysRole) {
        return mapper.add(sysRole);
    }

    public int update(SysRole sysRole) {
        return mapper.update(sysRole);
    }

    public int delete(Long id) {
        return mapper.delete(id);
    }

    public int addRight(Long roleId, Long resourceId) {
        return mapper.addRight(roleId, resourceId);
    }

    public int deleteRight(Long roleId, Long resourceId) {
        return mapper.deleteRight(roleId, resourceId);
    }

    public List<Long> findAllRights(Long roleId) {
        return mapper.findAllRights(roleId);
    }
}
