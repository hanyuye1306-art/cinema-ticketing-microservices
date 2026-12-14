package com.gouyan.movie.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * Movie 模块的查询条件。持久化实体使用 gouyan-system 的 SysMovie，
 * 由 Movie、演员和订单等业务共用，Mapper 结果与写入也使用该实体。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SysMovieVo {

    private String movieNameCn;

    private String movieNameEn;

    private Long movieAreaId;

    private Long movieAgeId;

    private Long movieCategoryId;

    private Date startDate;

    private Date endDate;

}
