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
@Component
public class FileUploadUtils {
    private static final long MAX_SIZE = 50L * 1024 * 1024;
    private static final int MAX_FILENAME_LENGTH = 100;
    private static final String URL_PREFIX = "/images/";
    private static final Pattern UPLOADED_IMAGE = Pattern.compile(
            "(?:actor|cinema|movie|user)/[0-9]{4}/[0-9]{2}/[0-9]{2}/[0-9a-f]{32}\\.(?:bmp|gif|jpg|jpeg|png)");

    private final Path imageDirectory;

    public FileUploadUtils(@Value("${gouyan.upload.directory:.runtime/uploads/images}") String directory) {
        imageDirectory = Paths.get(directory).toAbsolutePath().normalize();
    }

    public Path getImageDirectory() {
        return imageDirectory;
    }

    public String upload(String category, MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null && originalFilename.length() > MAX_FILENAME_LENGTH) {
            throw new FileNameLengthLimitExceededException("文件名称长度不能超过" + MAX_FILENAME_LENGTH);
        }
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
        if (!UPLOADED_IMAGE.matcher(relativePath).matches()) {
            throw new InvalidExtensionException("图片格式不支持");
        }

        Path destination = imageDirectory.resolve(relativePath);
        Files.createDirectories(destination.getParent());
        file.transferTo(destination);
        return URL_PREFIX + relativePath;
    }

    public boolean deleteFile(String filePath) throws IOException {
        if (filePath == null || !filePath.startsWith(URL_PREFIX)) {
            return false;
        }
        String relativePath = filePath.substring(URL_PREFIX.length());
        if (!UPLOADED_IMAGE.matcher(relativePath).matches()) {
            return false;
        }
        Path file = imageDirectory.resolve(relativePath);
        if (!Files.isRegularFile(file) || !file.toRealPath().startsWith(imageDirectory.toRealPath())) {
            return false;
        }
        return Files.deleteIfExists(file);
    }
}
