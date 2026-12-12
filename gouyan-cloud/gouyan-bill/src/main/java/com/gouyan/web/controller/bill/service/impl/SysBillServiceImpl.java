package com.gouyan.web.controller.bill.service.impl;

import com.gouyan.system.domin.SysBill;
import com.gouyan.web.controller.bill.dao.SysBillDao;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import com.gouyan.web.controller.bill.service.SysBillService;
import com.gouyan.common.exception.DataNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SysBillServiceImpl implements SysBillService {
    private final AdminDeleteGuard adminDeleteGuard;
    private final SysBillDao sysBillDao;

    public SysBillServiceImpl(AdminDeleteGuard adminDeleteGuard, SysBillDao sysBillDao) {
        this.adminDeleteGuard = adminDeleteGuard;
        this.sysBillDao = sysBillDao;
    }

    @Override
    public List<SysBill> findAll(SysBill sysBill) {
        return sysBillDao.findAll(sysBill);
    }

    @Override
    public SysBill findById(Long id) {
        return sysBillDao.findById(id);
    }

    @Override
    public Object add(SysBill sysBill) {
        int rows = sysBillDao.add(sysBill);
        return rows > 0 ? sysBill : rows;
    }

    @Override
    public int update(SysBill sysBill) {
        return sysBillDao.update(sysBill);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysBill", ids);
        int rows = 0;
        for(Long id : ids){
            SysBill bill = sysBillDao.findById(id);
            if (bill == null) {
                continue;
            }
            if (Boolean.TRUE.equals(bill.getBillState())) {
                throw new DataNotFoundException("已支付订单不能直接删除");
            }
            rows += sysBillDao.delete(id);
        }
        return rows;
    }

    @Override
    public Double todayBoxOffice() {
        return sysBillDao.todayBoxOffice();
    }
}
