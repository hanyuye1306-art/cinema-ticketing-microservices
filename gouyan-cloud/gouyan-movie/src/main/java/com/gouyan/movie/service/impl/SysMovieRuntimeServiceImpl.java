package com.gouyan.movie.service.impl;

import com.gouyan.system.domin.SysMovieRuntime;
import com.gouyan.system.mapper.SysMovieRuntimeMapper;
import com.gouyan.movie.service.SysMovieRuntimeService;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SysMovieRuntimeServiceImpl implements SysMovieRuntimeService {
    @Autowired
    private AdminDeleteGuard adminDeleteGuard;


    @Autowired
    private SysMovieRuntimeMapper sysMovieRuntimeMapper;

    @Override
    public List<SysMovieRuntime> findAll() {
        return sysMovieRuntimeMapper.findAll();
    }

    @Override
    public SysMovieRuntime findById(Long id) {
        return sysMovieRuntimeMapper.findById(id);
    }

    @Override
    public int add(SysMovieRuntime sysMovieRuntime) {
        return sysMovieRuntimeMapper.add(sysMovieRuntime);
    }

    @Override
    public int update(SysMovieRuntime sysMovieRuntime) {
        return sysMovieRuntimeMapper.update(sysMovieRuntime);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysMovieRuntime", ids);
        int rows = 0;
        for(Long id : ids){
            rows += sysMovieRuntimeMapper.delete(id);
        }
        return rows;
    }
}
