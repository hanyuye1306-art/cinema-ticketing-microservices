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
@Slf4j
@RestController
@RequestMapping("/upload")
public class FileUploadController {
    private final FileUploadUtils files;

    public FileUploadController(FileUploadUtils files) {
        this.files = files;
    }

    @PostMapping("/user")
    public ResponseResult uploadUser(@RequestParam("file") MultipartFile file) throws IOException {
        return upload("user", file);
    }

    @PostMapping("/movie")
    public ResponseResult uploadMovie(@RequestParam("file") MultipartFile file) throws IOException {
        return upload("movie", file);
    }

    @PostMapping("/cinema")
    public ResponseResult uploadCinema(@RequestParam("file") MultipartFile file) throws IOException {
        return upload("cinema", file);
    }

    @PostMapping("/actor")
    public ResponseResult uploadActor(@RequestParam("file") MultipartFile file) throws IOException {
        return upload("actor", file);
    }

    @RequestMapping("/delete")
    public ResponseResult deletePicture(@RequestParam(value = "filePath", required = false) String filePath)
            throws IOException {
        log.debug("清理上传图片，已删除={}", files.deleteFile(filePath));
        return ResponseResult.success();
    }

    private ResponseResult upload(String category, MultipartFile file) throws IOException {
        String filename = files.upload(category, file);
        log.debug("上传文件名：{}", filename);
        return ResponseResult.success((Object) filename);
    }
}
