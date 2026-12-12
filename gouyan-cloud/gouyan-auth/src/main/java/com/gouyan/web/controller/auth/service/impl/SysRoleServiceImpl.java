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

@Service
public class SysRoleServiceImpl implements SysRoleService {
    private final AdminDeleteGuard adminDeleteGuard;
    private final SysRoleDao sysRoleDao;

    public SysRoleServiceImpl(AdminDeleteGuard adminDeleteGuard, SysRoleDao sysRoleDao) {
        this.adminDeleteGuard = adminDeleteGuard;
        this.sysRoleDao = sysRoleDao;
    }

    @Override
    public List<SysRole> findAll() {
        return sysRoleDao.findAll();
    }

    @Override
    public SysRole findById(Long id) {
        return sysRoleDao.findById(id);
    }

    @Override
    public int add(SysRole sysRole) {
        return sysRoleDao.add(sysRole);
    }

    @Override
    public int update(SysRole sysRole) {
        return sysRoleDao.update(sysRole);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysRole", ids);
        adminDeleteGuard.removeRoleRights(ids);
        int rows = 0;
        for(Long id : ids){
            rows += sysRoleDao.delete(id);
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int allotRight(Long roleId, Long[] keys) {
        if (sysRoleDao.findById(roleId) == null || keys == null) {
            throw new DataNotFoundException("角色不存在或权限参数无效");
        }
        int rows = 0;
        HashSet<Long> originResources = new HashSet<>(sysRoleDao.findAllRights(roleId));

        for(Long id : keys){
            if(originResources.contains(id)){
                originResources.remove(id);
            }else{
                rows += sysRoleDao.addRight(roleId, id);
            }
        }
        for(Long id : originResources){
            rows += sysRoleDao.deleteRight(roleId, id);
        }
        return rows == 0 ? 1 : rows;
    }
}
