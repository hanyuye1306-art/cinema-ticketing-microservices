package com.gouyan.movie.controller;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.system.domin.SysMovieAge;
import com.gouyan.system.domin.SysMovieArea;
import com.gouyan.movie.service.SysMovieAreaService;
import com.gouyan.movie.service.SysMovieAgeService;
import com.gouyan.movie.service.SysMovieAreaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class SysMovieAreaController extends BaseController {
    @Autowired
    SysMovieAreaService sysMovieAreaService;

    @GetMapping("/sysMovieArea")
    public ResponseResult findAll(){
        startPage();
        List<SysMovieArea> data = sysMovieAreaService.findAll();
        return getResult(data);
    }

    @GetMapping("/sysMovieArea/{id}")
    public ResponseResult findById(@PathVariable Long id){
        return getResult(sysMovieAreaService.findById(id));
    }

    @PostMapping("/sysMovieArea")
    public ResponseResult add(@Validated @RequestBody SysMovieArea sysMovieArea){
        return getResult(sysMovieAreaService.add(sysMovieArea));
    }


    @PutMapping("/sysMovieArea")
    public ResponseResult update(@Validated @RequestBody SysMovieArea sysMovieArea){
        return getResult(sysMovieAreaService.update(sysMovieArea));
    }

    @DeleteMapping("/sysMovieArea/{ids}")
    public ResponseResult delete(@PathVariable Long[] ids){
        return getResult(sysMovieAreaService.delete(ids));
    }
}
