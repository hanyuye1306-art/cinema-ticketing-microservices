package com.gouyan.web.controller.hall.service.impl;

import com.gouyan.system.domin.SysHall;
import com.gouyan.web.controller.hall.dao.SysHallDao;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import com.gouyan.web.controller.hall.service.SysHallService;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;


@Service
public class SysHallServiceImpl implements SysHallService {
    private final AdminDeleteGuard adminDeleteGuard;
    private final SysHallDao sysHallDao;

    public SysHallServiceImpl(AdminDeleteGuard adminDeleteGuard, SysHallDao sysHallDao) {
        this.adminDeleteGuard = adminDeleteGuard;
        this.sysHallDao = sysHallDao;
    }

    @Override
    public List<SysHall> findAll(SysHall sysHall) {
        return sysHallDao.findAll(sysHall);
    }

    @Override
    public SysHall findByCinemaIdAndHallId(SysHall sysHall) {
        return sysHallDao.findByCinemaIdAndHallId(sysHall);
    }

    @Override
    public int add(SysHall sysHall) {
        return sysHallDao.add(sysHall);
    }

    @Override
    public int update(SysHall sysHall) {
        return sysHallDao.update(sysHall);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(SysHall[] sysHalls) {
        adminDeleteGuard.checkHalls(sysHalls);
        int rows = 0;
        for (SysHall sysHall : sysHalls) {
            rows += sysHallDao.delete(sysHall);
        }
        return rows;
    }
}
