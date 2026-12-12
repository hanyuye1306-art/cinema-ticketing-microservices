package com.gouyan.movie.service.impl;

import com.gouyan.system.domin.SysMovieArea;
import com.gouyan.system.mapper.SysMovieAreaMapper;
import com.gouyan.movie.service.SysMovieAreaService;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SysMovieAreaServiceImpl implements SysMovieAreaService {
    @Autowired
    private AdminDeleteGuard adminDeleteGuard;

    @Autowired
    SysMovieAreaMapper sysMovieAreaMapper;

    @Override
    public List<SysMovieArea> findAll() {
        return sysMovieAreaMapper.findAll();
    }

    @Override
    public SysMovieArea findById(Long id) {
        return sysMovieAreaMapper.findById(id);
    }

    @Override
    public int add(SysMovieArea sysMovieArea) {
        return sysMovieAreaMapper.add(sysMovieArea);
    }

    @Override
    public int update(SysMovieArea sysMovieArea) {
        return sysMovieAreaMapper.update(sysMovieArea);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysMovieArea", ids);
        int rows = 0;
        for (Long id : ids) {
            rows += sysMovieAreaMapper.delete(id);
        }
        return rows;
    }
}
