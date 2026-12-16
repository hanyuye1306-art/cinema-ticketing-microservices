/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.response。
 * 文件职责：承载 响应结果 相关的类型和操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.response;

import com.gouyan.common.constant.HttpStatus;
import java.util.HashMap;

/**
 * 响应消息结果，使用Map存储
 */
// public 允许其他类访问。继承 HashMap<String, Object>，可复用父类成员。
public class ResponseResult extends HashMap<String, Object> {

    // serialVersionUID 保存serialVersionUID，long 基本整数类型，适合较大数值。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long serialVersionUID = 1L;

    //状态码的key
    private static final String CODE = "code";

    //操作结果信息key
    private static final String MESSAGE = "msg";

    //返回数据的key
    private static final String DATA = "data";

    /**
     * 空的响应消息结果
     */
    public ResponseResult(){
    }

    /**
     * 不包含数据的响应消息
     * @param code
     * @param msg
     */
    public ResponseResult(int code, String msg){
        super.put(CODE, code);
        super.put(MESSAGE, msg);
    }

    /**
     * 构造响应消息
     * @param code 状态码
     * @param msg 响应消息
     * @param data 响应数据
     */
    public ResponseResult(int code, String msg, Object data){
        super.put(CODE, code);
        super.put(MESSAGE, msg);
        if(data != null){
            super.put(DATA, data);
        }
    }

    /* 返回成功消息 */
    public static ResponseResult success(){
        return success("操作成功");
    }

    // success。参数 msg（msg，String）。返回 统一 HTTP 响应 ResponseResult。
    public static ResponseResult success(String msg){
        return success(msg, null);
    }

    // success。参数 data（data，Object）。返回 统一 HTTP 响应 ResponseResult。
    public static ResponseResult success(Object data){
        return success("操作成功", data);
    }

    /**
     * 返回成功消息
     * @param msg 响应消息
     * @param data 响应数据
     * @return 响应消息对象
     */
    public static ResponseResult success(String msg, Object data){
        return new ResponseResult(HttpStatus.SUCCESS, msg, data);
    }


    /* 返回错误消息 */
    public static ResponseResult error(){
        return error("操作失败");
    }

    // error。参数 msg（msg，String）。返回 统一 HTTP 响应 ResponseResult。
    public static ResponseResult error(String msg){
        return error(msg, null);
    }

    /**
     * 指定返回错误状态码的错误消息
     * @param code
     * @param msg
     * @return
     */
    public static ResponseResult error(int code, String msg){
        return new ResponseResult(code, msg, null);
    }

    /**
     * 默认类型错误消息(500)
     * @param msg
     * @param data
     * @return
     */
    public static ResponseResult error(String msg, Object data){
        return new ResponseResult(HttpStatus.ERROR, msg, data);
    }
}
