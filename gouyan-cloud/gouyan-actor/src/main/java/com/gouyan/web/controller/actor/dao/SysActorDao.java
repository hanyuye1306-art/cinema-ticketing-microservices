package com.gouyan.web.controller.actor.dao;

import com.gouyan.system.domin.SysActor;
import com.gouyan.system.mapper.SysActorMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysActorDao {
    private final SysActorMapper mapper;

    public SysActorDao(SysActorMapper mapper) {
        this.mapper = mapper;
    }

    public List<SysActor> findAll(SysActor sysActor) {
        return mapper.findAll(sysActor);
    }

    public SysActor findById(Long id) {
        return mapper.findById(id);
    }

    public int add(SysActor sysActor) {
        return mapper.add(sysActor);
    }

    public int update(SysActor sysActor) {
        return mapper.update(sysActor);
    }

    public int delete(Long id) {
        return mapper.delete(id);
    }

    public SysActor findActorById(Long id) {
        return mapper.findActorById(id);
    }
}
