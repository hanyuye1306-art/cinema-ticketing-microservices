/*
 * 所在模块：gouyan-bill。 包：com.gouyan.web.controller.bill.fallback。
 * 文件职责：跨服务调用组件，参与构造请求或处理远程调用失败。
 * 阅读位置：从本类可继续追踪 MovieFeignClient 的实现或映射。
 */
package com.gouyan.web.controller.bill.fallback;

import com.gouyan.common.response.ResponseResult;
import com.gouyan.web.controller.bill.client.MovieFeignClient;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Movie Feign 调用失败、超时或被熔断后的结构化降级响应。
 */
// Lombok 生成 log 日志字段；移除后对该字段的引用需要自行声明日志对象。
@Slf4j
// 让 Spring 扫描并管理这个通用组件；移除后若无其他注册方式，注入它的地方可能启动失败。
@Component
// public 允许其他类访问。与 FallbackFactory<MovieFeignClient> 建立接口关系，供调用方按约定使用。
public class MovieFeignFallbackFactory implements FallbackFactory<MovieFeignClient> {

    // 工厂接收调用失败原因，记录异常类型和消息，返回提供结构化降级响应的 Feign 接口实现。
    // failureMessage 随业务响应返回，可能包含下游异常细节。
    // 要求编译器确认此方法覆盖父类或实现接口的方法；移除后正确写法仍可运行，但失去这项显式检查。
    @Override
    public MovieFeignClient create(Throwable cause) {
        String failureType = cause == null ? "Unknown" : cause.getClass().getSimpleName();
        String failureMessage = cause == null ? "unknown" : cause.getMessage();
        log.warn("Movie Feign fallback triggered, type={}, message={}",
                failureType, failureMessage);

        return (movieId, token) -> {
            ResponseResult result = ResponseResult.error(503, "电影服务暂时不可用，已触发Hystrix降级");
            result.put("fallback", true);
            result.put("movieId", movieId);
            result.put("failureType", failureType);
            result.put("failureMessage", failureMessage);
            return result;
        };
    }
}
