package com.gouyan.web.controller.bill.dao;

import com.gouyan.system.domin.SysBill;
import com.gouyan.system.mapper.SysBillMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysBillDao {
    private final SysBillMapper mapper;

    public SysBillDao(SysBillMapper mapper) {
        this.mapper = mapper;
    }

    public List<SysBill> findAll(SysBill sysBill) {
        return mapper.findAll(sysBill);
    }

    public SysBill findById(Long id) {
        return mapper.findById(id);
    }

    public int add(SysBill sysBill) {
        return mapper.add(sysBill);
    }

    public int update(SysBill sysBill) {
        return mapper.update(sysBill);
    }

    public int delete(Long id) {
        return mapper.delete(id);
    }

    public Double todayBoxOffice() {
        return mapper.todayBoxOffice();
    }
}
