/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.file。
 * 文件职责：工具类，集中提供调用方可复用的操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.file;

import com.gouyan.common.exception.FileNameLengthLimitExceededException;
import com.gouyan.common.exception.FileSizeLimitExceededException;
import com.gouyan.common.exception.InvalidExtensionException;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

/** Stores uploaded images on disk and keeps their public URLs independent of the host OS. */
// 让 Spring 扫描并管理这个通用组件；移除后若无其他注册方式，注入它的地方可能启动失败。
@Component
// public 允许其他类访问。
public class FileUploadUtils {
    // MAX_SIZE 保存大小，long 基本整数类型，适合较大数值。在 upload 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final long MAX_SIZE = 50L * 1024 * 1024;
    // MAX_FILENAME_LENGTH 保存MAX_FILENAME_LENGTH，int 基本整数类型。在 upload 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final int MAX_FILENAME_LENGTH = 100;
    // URL_PREFIX 保存URL_PREFIX，String 文本，保留字符形式。在 upload、deleteFile 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final String URL_PREFIX = "/images/";
    // UPLOADED_IMAGE 保存UPLOADED_IMAGE，Pattern 类型。在 upload、deleteFile 中使用。private 将访问限制在所属类内，static 表示由类持有或调用，final 限制再次赋值。
    private static final Pattern UPLOADED_IMAGE = Pattern.compile(
            "(?:actor|cinema|movie|user)/[0-9]{4}/[0-9]{2}/[0-9]{2}/[0-9a-f]{32}\\.(?:bmp|gif|jpg|jpeg|png)");

    // imageDirectory 保存imageDirectory，Path 类型。在 getImageDirectory、upload、deleteFile 中使用。private 将访问限制在所属类内，final 限制再次赋值。
    private final Path imageDirectory;

    // 构造器在 new 或 Spring 创建对象时执行，没有返回类型。参数 directory（directory，String）。
    // 参数 directory 上的 @Value。从 Spring 配置注入值，冒号后的内容是缺省值；移除后这里不再从配置取值。
    public FileUploadUtils(@Value("${gouyan.upload.directory:.runtime/uploads/images}") String directory) {
        imageDirectory = Paths.get(directory).toAbsolutePath().normalize();
    }

    // 访问ImageDirectory。返回 Path。
    public Path getImageDirectory() {
        return imageDirectory;
    }

    // upload。方法中调用 file.getOriginalFilename、originalFilename.length、file.getSize、extension.isEmpty、file.getContentType。参数 category（类别，String），file（file，MultipartFile）。返回 String。
    public String upload(String category, MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        // if 检查 (originalFilename != null && originalFilename.length() > MAX_FILENAME_LENGTH)，成立时抛出异常并中断本次处理。
        if (originalFilename != null && originalFilename.length() > MAX_FILENAME_LENGTH) {
            throw new FileNameLengthLimitExceededException("文件名称长度不能超过" + MAX_FILENAME_LENGTH);
        }
        // if 检查 (file.getSize() > MAX_SIZE)，成立时抛出异常并中断本次处理。
        if (file.getSize() > MAX_SIZE) {
            throw new FileSizeLimitExceededException("文件大小不能超过50MB");
        }

        String extension = FilenameUtils.getExtension(originalFilename);
        if (extension == null || extension.isEmpty()) {
            String contentType = file.getContentType();
            extension = contentType == null ? "" : MimeTypeUtils.getExtension(contentType);
        }
        extension = extension.toLowerCase(Locale.ROOT);
        String relativePath = category + "/" + DateFormatUtils.format(new Date(), "yyyy/MM/dd")
                + "/" + UUID.randomUUID().toString().replace("-", "") + "." + extension;
        // if 检查 (!UPLOADED_IMAGE.matcher(relativePath).matches())，成立时抛出异常并中断本次处理。
        if (!UPLOADED_IMAGE.matcher(relativePath).matches()) {
            throw new InvalidExtensionException("图片格式不支持");
        }

        Path destination = imageDirectory.resolve(relativePath);
        Files.createDirectories(destination.getParent());
        file.transferTo(destination);
        return URL_PREFIX + relativePath;
    }

    // deleteFile。方法中调用 filePath.startsWith、filePath.substring、imageDirectory.resolve、file.toRealPath、imageDirectory.toRealPath。参数 filePath（filePath，String）。返回 boolean。
    public boolean deleteFile(String filePath) throws IOException {
        // if 检查 (filePath == null || !filePath.startsWith(URL_PREFIX))，成立时立即返回并跳过后续语句。
        if (filePath == null || !filePath.startsWith(URL_PREFIX)) {
            return false;
        }
        String relativePath = filePath.substring(URL_PREFIX.length());
        // if 检查 (!UPLOADED_IMAGE.matcher(relativePath).matches())，成立时立即返回并跳过后续语句。
        if (!UPLOADED_IMAGE.matcher(relativePath).matches()) {
            return false;
        }
        Path file = imageDirectory.resolve(relativePath);
        // if 检查 (!Files.isRegularFile(file) || !file.toRealPath().startsWith(imageDirectory.toRealPath()))，成立时立即返回并跳过后续语句。
        if (!Files.isRegularFile(file) || !file.toRealPath().startsWith(imageDirectory.toRealPath())) {
            return false;
        }
        return Files.deleteIfExists(file);
    }
}
