/*
 * 所在模块：gouyan-framework。 包：com.gouyan.framework.exception。
 * 文件职责：承载 GlobalExceptionHandler 相关的类型和操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.framework.exception;

import com.gouyan.common.constant.HttpStatus;
import com.gouyan.common.exception.DataNotFoundException;
import com.gouyan.common.response.ResponseResult;
import org.apache.shiro.authc.AuthenticationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 配置异常处理器，管理全局异常
 */
// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// 将异常处理等逻辑集中应用于多个控制器；移除后不会通过该机制全局处理。
@ControllerAdvice
// public 允许其他类访问。
public class GlobalExceptionHandler {

    //定义Logger，方便控制台显示错误信息
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理验证不通过异常，将错误信息响应给前端
     * @return 错误响应信息
     */
    // 将指定异常交给该方法转成 HTTP 响应；移除后该异常交给其他处理器或框架默认处理。
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseResult methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException e){
        //打印日志
        //获取该异常的结果
        BindingResult bindingResult = e.getBindingResult();
        //获取错误msg
        String msg = bindingResult.getAllErrors().get(0).getDefaultMessage();
        // Validation exceptions may contain rejected passwords or verification codes.
        log.warn("请求参数校验失败: {}", msg);
        return ResponseResult.error(msg);
    }

    // sqlIntegrityConstraintViolationExceptionHandler。方法中调用 log.error、e.getMessage。参数 e（e，SQLIntegrityConstraintViolationException）。返回 统一 HTTP 响应 ResponseResult。
    // 将指定异常交给该方法转成 HTTP 响应；移除后该异常交给其他处理器或框架默认处理。
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public ResponseResult sqlIntegrityConstraintViolationExceptionHandler(SQLIntegrityConstraintViolationException e){
        log.error(e.getMessage(), e);
        return ResponseResult.error("插入或修改操作不合法");
    }

    // dataNotFoundExceptionHandler。方法中调用 log.warn、e.getMessage。参数 e（e，DataNotFoundException）。返回 统一 HTTP 响应 ResponseResult。
    // 将指定异常交给该方法转成 HTTP 响应；移除后该异常交给其他处理器或框架默认处理。
    @ExceptionHandler(DataNotFoundException.class)
    public ResponseResult dataNotFoundExceptionHandler(DataNotFoundException e){
        log.warn(e.getMessage());
        return ResponseResult.error(e.getMessage());
    }

    // noSuchMethodExceptionHandler。方法中调用 log.warn、e.getMessage。参数 e（e，NoSuchMethodException）。返回 统一 HTTP 响应 ResponseResult。
    // 将指定异常交给该方法转成 HTTP 响应；移除后该异常交给其他处理器或框架默认处理。
    @ExceptionHandler(NoSuchMethodException.class)
    public ResponseResult noSuchMethodExceptionHandler(NoSuchMethodException e){
        log.warn(e.getMessage());
        return ResponseResult.error("抱歉，服务器内部出现了些问题");
    }

    // illegalAccessExceptionHandler。方法中调用 log.warn、e.getMessage。参数 e（e，IllegalAccessException）。返回 统一 HTTP 响应 ResponseResult。
    // 将指定异常交给该方法转成 HTTP 响应；移除后该异常交给其他处理器或框架默认处理。
    @ExceptionHandler(IllegalAccessException.class)
    public ResponseResult illegalAccessExceptionHandler(IllegalAccessException e){
        log.warn(e.getMessage());
        return ResponseResult.error("抱歉，服务器内部出现了些问题");
    }

    // IOExceptionHandler。方法中调用 log.warn、e.getMessage。参数 e（e，IOException）。返回 统一 HTTP 响应 ResponseResult。
    // 将指定异常交给该方法转成 HTTP 响应；移除后该异常交给其他处理器或框架默认处理。
    @ExceptionHandler(IOException.class)
    public ResponseResult IOExceptionHandler(IOException e){
        log.warn(e.getMessage());
        return ResponseResult.error("文件信息错误，原因：" + e.getMessage());
    }

    // authenticationExceptionHandler。方法中调用 log.warn、e.getMessage。参数 e（e，AuthenticationException）。返回 统一 HTTP 响应 ResponseResult。
    // 将指定异常交给该方法转成 HTTP 响应；移除后该异常交给其他处理器或框架默认处理。
    @ExceptionHandler(AuthenticationException.class)
    public ResponseResult authenticationExceptionHandler(AuthenticationException e){
        log.warn(e.getMessage());
        return ResponseResult.error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

}
