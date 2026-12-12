package com.gouyan.web.controller.cinema.dao;

import com.gouyan.system.domin.SysCinema;
import com.gouyan.system.domin.vo.SysCinemaVo;
import com.gouyan.system.mapper.SysCinemaMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysCinemaDao {
    private final SysCinemaMapper mapper;

    public SysCinemaDao(SysCinemaMapper mapper) {
        this.mapper = mapper;
    }

    public List<SysCinema> findAll(SysCinemaVo sysCinemaVo) {
        return mapper.findAll(sysCinemaVo);
    }

    public SysCinema findById(Long id) {
        return mapper.findById(id);
    }

    public int add(SysCinema sysCinema) {
        return mapper.add(sysCinema);
    }

    public int update(SysCinema sysCinema) {
        return mapper.update(sysCinema);
    }

    public int delete(Long id) {
        return mapper.delete(id);
    }

    public SysCinema findCinemaById(Long id) {
        return mapper.findCinemaById(id);
    }
}
