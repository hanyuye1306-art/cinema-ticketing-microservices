/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.service.impl。
 * 文件职责：业务层实现，供调用方通过服务接口或 Spring 注入使用。
 * 阅读位置：从本类可继续追踪 MovieFeignClient、BillMovieQueryService 的实现或映射。
 */
package com.gouyan.web.controller.bill.service.impl;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.web.controller.bill.client.MovieFeignClient;
import com.gouyan.web.controller.bill.service.BillMovieQueryService;
import com.netflix.hystrix.contrib.javanica.annotation.HystrixCommand;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

// Lombok 生成 log 日志字段；移除后对该字段的引用需要自行声明日志对象。
@Slf4j
// 声明业务层组件，Spring 扫描后管理该类并支持注入和代理；移除后需通过其他方式注册。
@Service
// public 允许其他类访问。与 BillMovieQueryService 建立接口关系，供调用方按约定使用。
public class BillMovieQueryServiceImpl implements BillMovieQueryService {

    // movieFeignClient 保存电影FeignClient，MovieFeignClient 类型。在 findMovieById 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final MovieFeignClient movieFeignClient;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 movieFeignClient（电影FeignClient，MovieFeignClient）。
    public BillMovieQueryServiceImpl(MovieFeignClient movieFeignClient) {
        // 构造器注入：Spring 把已注册的 Feign 代理作为参数传进来，this 指当前业务对象。final 字段在这里保存引用。
        this.movieFeignClient = movieFeignClient;
    }

    // findMovieById。方法中调用 log.info、movieFeignClient.findById、result.get。参数 movieId（电影标识，Long），token（令牌，String）。返回 统一 HTTP 响应 ResponseResult。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    // 让 Spring 代理经 Hystrix 执行方法。commandKey 用于独立统计与配置，fallbackMethod 指定失败或断路时的回退；移除后直接执行普通方法。
    @HystrixCommand(commandKey = "billMovieQuery", fallbackMethod = "findMovieByIdFallback")
    public ResponseResult findMovieById(Long movieId, String token) {
        // 调用链：SysBillController → BillMovieQueryService 的 Hystrix 代理 → 本方法 → Feign → Ribbon/Eureka → 电影服务。
        log.info("Bill service is querying movie {} through OpenFeign client gouyan-movie", movieId);
        // 三元表达式先判断 token 是否为 null，为空传空字符串，否则原样转发。
        ResponseResult result = movieFeignClient.findById(movieId, token == null ? "" : token);
        // if 检查 (!Integer.valueOf(200).equals(result.get("code")))，成立时抛出异常并中断本次处理。
        // Feign 自己的回退也能返回 ResponseResult；这里只认可业务码 200。其他业务码转成异常，让外层 Hystrix 计为失败。
        if (!Integer.valueOf(200).equals(result.get("code"))) {
            throw new IllegalStateException("Movie Feign degraded: failureType="
                    + result.get("failureType") + ", failureMessage=" + result.get("failureMessage"));
        }
        log.info("Bill service received movie {} response through OpenFeign, code={}", movieId, result.get("code"));
        return result;
    }

    // findMovieByIdFallback。方法中调用 log.warn、cause.getClass、cause.getMessage、result.put。参数 movieId（电影标识，Long），token（令牌，String），cause（cause，Throwable）。返回 统一 HTTP 响应 ResponseResult。
    public ResponseResult findMovieByIdFallback(Long movieId, String token, Throwable cause) {
        // 当执行抛错、超时或断路器打开时，Hystrix 可调用此方法；cause 保存这次失败的原因。
        // 返回 Map 形式的统一业务响应，附上 fallback 状态和电影 ID，供前端识别降级。
        log.warn("Bill movie query Hystrix fallback, movieId={}, type={}, message={}",
                movieId, cause.getClass().getSimpleName(), cause.getMessage());
        ResponseResult result = ResponseResult.error(503, "电影服务暂时不可用，已触发Hystrix降级");
        result.put("fallback", true);
        result.put("movieId", movieId);
        result.put("failureType", cause.getClass().getSimpleName());
        result.put("failureMessage", cause.getMessage());
        return result;
    }

}
