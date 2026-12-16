/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.controller。
 * 文件职责：HTTP 请求入口，负责接收参数、调用下层并形成响应。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.controller;

import com.gouyan.common.file.FileUploadUtils;
import com.gouyan.common.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 封装图片上传请求
 */
// Lombok 生成 log 日志字段；移除后对该字段的引用需要自行声明日志对象。
@Slf4j
// 声明 HTTP 控制器，并将返回值写入响应体；移除后若无替代映射配置，Spring 不会注册这些接口。
@RestController
// 给控制器或方法声明 HTTP 路径等匹配条件；类上的路径与方法路径组合，移除会改变路由匹配。
@RequestMapping("/upload")
// public 允许其他类访问。
public class FileUploadController {
    // files 保存files，FileUploadUtils 类型。在 deletePicture、upload 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final FileUploadUtils files;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 files（files，FileUploadUtils）。
    public FileUploadController(FileUploadUtils files) {
        this.files = files;
    }

    // uploadUser。参数 file（file，MultipartFile）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 file 上的 @RequestParam。从查询字符串或表单绑定参数，可配置参数名、必填或默认值；移除后这组显式绑定规则失效。
    @PostMapping("/user")
    public ResponseResult uploadUser(@RequestParam("file") MultipartFile file) throws IOException {
        return upload("user", file);
    }

    // uploadMovie。参数 file（file，MultipartFile）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 file 上的 @RequestParam。从查询字符串或表单绑定参数，可配置参数名、必填或默认值；移除后这组显式绑定规则失效。
    @PostMapping("/movie")
    public ResponseResult uploadMovie(@RequestParam("file") MultipartFile file) throws IOException {
        return upload("movie", file);
    }

    // uploadCinema。参数 file（file，MultipartFile）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 file 上的 @RequestParam。从查询字符串或表单绑定参数，可配置参数名、必填或默认值；移除后这组显式绑定规则失效。
    @PostMapping("/cinema")
    public ResponseResult uploadCinema(@RequestParam("file") MultipartFile file) throws IOException {
        return upload("cinema", file);
    }

    // uploadActor。参数 file（file，MultipartFile）。返回 统一 HTTP 响应 ResponseResult。
    // 将 POST 请求映射到方法；移除后此路径的 POST 请求不会经此映射进入方法。
    // 参数 file 上的 @RequestParam。从查询字符串或表单绑定参数，可配置参数名、必填或默认值；移除后这组显式绑定规则失效。
    @PostMapping("/actor")
    public ResponseResult uploadActor(@RequestParam("file") MultipartFile file) throws IOException {
        return upload("actor", file);
    }

    // deletePicture。方法中调用 log.debug、files.deleteFile。参数 filePath（filePath，String）。返回 统一 HTTP 响应 ResponseResult。
    // 给控制器或方法声明 HTTP 路径等匹配条件；类上的路径与方法路径组合，移除会改变路由匹配。
    // 参数 filePath 上的 @RequestParam。从查询字符串或表单绑定参数，可配置参数名、必填或默认值；移除后这组显式绑定规则失效。
    @RequestMapping("/delete")
    public ResponseResult deletePicture(@RequestParam(value = "filePath", required = false) String filePath)
            throws IOException {
        log.debug("清理上传图片，已删除={}", files.deleteFile(filePath));
        return ResponseResult.success();
    }

    // upload。方法中调用 files.upload、log.debug。参数 category（类别，String），file（file，MultipartFile）。返回 统一 HTTP 响应 ResponseResult。
    private ResponseResult upload(String category, MultipartFile file) throws IOException {
        String filename = files.upload(category, file);
        log.debug("上传文件名：{}", filename);
        return ResponseResult.success((Object) filename);
    }
}
