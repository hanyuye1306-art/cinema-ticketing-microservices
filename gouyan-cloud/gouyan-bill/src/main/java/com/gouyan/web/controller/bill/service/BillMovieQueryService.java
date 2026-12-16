/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.service。
 * 文件职责：业务层服务，定义或组织调用方可使用的业务操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.web.controller.bill.service;

import com.gouyan.common.response.ResponseResult;

/**
 * 订单服务的只读电影信息查询业务。
 */
// public 允许其他类访问。interface 声明调用契约，实际工作由实现类或框架代理完成。
public interface BillMovieQueryService {

    // findMovieById。调用方依赖此方法签名，运行时由实现提供行为。参数 movieId（电影标识，Long），token（令牌，String）。返回 统一 HTTP 响应 ResponseResult。
    ResponseResult findMovieById(Long movieId, String token);
}
