package com.gouyan.system.mapper;

import com.gouyan.system.domin.SysMovie;

import java.util.List;

/** Movie statements used by session/cinema result maps and the payment transaction. */
public interface SharedMovieMapper {
    SysMovie findById(Long id);

    SysMovie findOne(Long id);

    int update(SysMovie movie);

    List<SysMovie> findByCinemaId(Long id);
}
