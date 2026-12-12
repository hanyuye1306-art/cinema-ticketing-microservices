package com.gouyan.web.controller.hall.dao;

import com.gouyan.system.domin.SysHall;
import com.gouyan.system.mapper.SysHallMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysHallDao {
    private final SysHallMapper mapper;

    public SysHallDao(SysHallMapper mapper) {
        this.mapper = mapper;
    }

    public List<SysHall> findAll(SysHall sysHall) {
        return mapper.findAll(sysHall);
    }

    public SysHall findByCinemaIdAndHallId(SysHall sysHall) {
        return mapper.findByCinemaIdAndHallId(sysHall);
    }

    public int add(SysHall sysHall) {
        return mapper.add(sysHall);
    }

    public int update(SysHall sysHall) {
        return mapper.update(sysHall);
    }

    public int delete(SysHall sysHall) {
        return mapper.delete(sysHall);
    }
}
