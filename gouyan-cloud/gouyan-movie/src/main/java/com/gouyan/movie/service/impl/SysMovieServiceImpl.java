package com.gouyan.movie.service.impl;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.system.domin.SysMovie;
import com.netflix.hystrix.contrib.javanica.annotation.HystrixCommand;
import lombok.extern.slf4j.Slf4j;
import com.gouyan.movie.entity.SysMovieVo;
import com.gouyan.movie.dao.SysMovieDao;
import com.gouyan.system.service.impl.AdminDeleteGuard;
import com.gouyan.movie.service.SysMovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SysMovieServiceImpl implements SysMovieService {
    @Autowired
    private AdminDeleteGuard adminDeleteGuard;


    private final SysMovieDao sysMovieDao;

    public SysMovieServiceImpl(SysMovieDao sysMovieDao) {
        this.sysMovieDao = sysMovieDao;
    }

    @Override
    public List<SysMovie> findAll(SysMovieVo sysMovieVo) {
        return sysMovieDao.findAll(sysMovieVo);
    }

    @Override
    @HystrixCommand(commandKey = "movieFindById", fallbackMethod = "findByIdFallback")
    public ResponseResult findById(Long id) {
        return ResponseResult.success(sysMovieDao.findById(id));
    }

    public ResponseResult findByIdFallback(Long id, Throwable cause) {
        log.warn("电影详情查询降级，movieId={}", id, cause);
        return ResponseResult.error(503, "电影服务暂时不可用");
    }

    @Override
    public SysMovie findOne(Long id) {
        return sysMovieDao.findOne(id);
    }

    @Override
    public int add(SysMovie sysMovie) {
        if (sysMovie.getMovieScore() == null) sysMovie.setMovieScore(0.0);
        if (sysMovie.getMovieBoxOffice() == null) sysMovie.setMovieBoxOffice(0.0);
        if (sysMovie.getMovieRateNum() == null) sysMovie.setMovieRateNum(0);
        return sysMovieDao.add(sysMovie);
    }

    @Override
    public int update(SysMovie sysMovie) {
        return sysMovieDao.update(sysMovie);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long[] ids) {
        adminDeleteGuard.check("sysMovie", ids);
        int rows = 0;
        for(Long id : ids){
            rows += sysMovieDao.delete(id);
        }
        return rows;
    }

    @Override
    public SysMovie findMovieById(Long id) {
        return sysMovieDao.findMovieById(id);
    }

    @Override
    public List<SysMovie> findByCinemaId(Long id) {
        return sysMovieDao.findByCinemaId(id);
    }

    /**
     * 热映口碑榜 昨日热映的电影里，按评分取前10
     * @return
     */
    @Override
    public List<SysMovie> hotMovieList() {
        return sysMovieDao.hotMovieList();
    }

    /**
     * 国内票房榜 已上映的国内电影里，按票房取前10 国内电影 areaid = 1、5、6
     * @return
     */
    @Override
    public List<SysMovie> domesticBoxOfficeList() {
        return sysMovieDao.domesticBoxOfficeList();
    }

    /**
     * 欧美票房榜 已上映的欧美电影里，按票房取前10 欧美电影 areaid = 2、9、10、11、12、13、14
     * @return
     */
    @Override
    public List<SysMovie> europeanAndAmericanBoxOfficeList() {
        return sysMovieDao.europeanAndAmericanBoxOfficeList();
    }

    /**
     * top100榜 所有已上映影片按评分、评分人数取前100
     * @return
     */
    @Override
    public List<SysMovie> top100List() {
        return sysMovieDao.top100List();
    }
}
