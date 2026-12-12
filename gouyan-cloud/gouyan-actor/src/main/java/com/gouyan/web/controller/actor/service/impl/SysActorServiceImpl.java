package com.gouyan.web.controller.actor.service.impl;

import com.gouyan.system.domin.SysActor;
import com.gouyan.web.controller.actor.dao.SysActorDao;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import com.gouyan.web.controller.actor.service.SysActorService;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;


@Service
public class SysActorServiceImpl implements SysActorService {
    private final AdminDeleteGuard adminDeleteGuard;
    private final SysActorDao sysActorDao;

    public SysActorServiceImpl(AdminDeleteGuard adminDeleteGuard, SysActorDao sysActorDao) {
        this.adminDeleteGuard = adminDeleteGuard;
        this.sysActorDao = sysActorDao;
    }

    @Override
    public List<SysActor> findAll(SysActor sysActor) {
        return sysActorDao.findAll(sysActor);
    }

    @Override
    public SysActor findById(Long id) {
        return sysActorDao.findById(id);
    }

    @Override
    public int add(SysActor sysActor) {
        return sysActorDao.add(sysActor);
    }

    @Override
    public int update(SysActor sysActor) {
        return sysActorDao.update(sysActor);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysActor", ids);
        int rows = 0;
        for (Long id : ids) {
            rows += sysActorDao.delete(id);
        }
        return rows;
    }

    @Override
    public SysActor findActorById(Long id) {
        return sysActorDao.findActorById(id);
    }
}
