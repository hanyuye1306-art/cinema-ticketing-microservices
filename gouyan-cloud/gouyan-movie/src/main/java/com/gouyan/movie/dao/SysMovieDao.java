package com.gouyan.movie.dao;

import com.gouyan.movie.mapper.SysMovieMapper;
import com.gouyan.system.domin.SysMovie;
import com.gouyan.movie.entity.SysMovieVo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysMovieDao {
    private final SysMovieMapper mapper;

    public SysMovieDao(SysMovieMapper mapper) {
        this.mapper = mapper;
    }

    public List<SysMovie> findAll(SysMovieVo sysMovieVo) {
        return mapper.findAll(sysMovieVo);
    }

    public SysMovie findById(Long id) {
        return mapper.findById(id);
    }

    public SysMovie findOne(Long id) {
        return mapper.findOne(id);
    }

    public int add(SysMovie sysMovie) {
        return mapper.add(sysMovie);
    }

    public int update(SysMovie sysMovie) {
        return mapper.update(sysMovie);
    }

    public int delete(Long id) {
        return mapper.delete(id);
    }

    public SysMovie findMovieById(Long id) {
        return mapper.findMovieById(id);
    }

    public List<SysMovie> findByCinemaId(Long id) {
        return mapper.findByCinemaId(id);
    }

    public List<SysMovie> hotMovieList() {
        return mapper.hotMovieList();
    }

    public List<SysMovie> domesticBoxOfficeList() {
        return mapper.domesticBoxOfficeList();
    }

    public List<SysMovie> europeanAndAmericanBoxOfficeList() {
        return mapper.europeanAndAmericanBoxOfficeList();
    }

    public List<SysMovie> top100List() {
        return mapper.top100List();
    }
}
