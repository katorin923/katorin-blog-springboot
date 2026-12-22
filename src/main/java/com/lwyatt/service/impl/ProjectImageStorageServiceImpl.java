package com.lwyatt.service.impl;

import com.lwyatt.service.ProjectImageStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ProjectImageStorageServiceImpl implements ProjectImageStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");
    private static final String PROJECT_UPLOAD_SUBDIR = "projects";

    private final Path uploadRootPath;
    //去配置文件找，没找到就uploads
    public ProjectImageStorageServiceImpl(@Value("${app.upload-dir:uploads}") String uploadDir) {
        //赋值绝对路径
        this.uploadRootPath = Paths.get(uploadDir).toAbsolutePath().normalize();
    }
    //图片处理，传入新旧文件
    @Override
    public String storeProjectImage(MultipartFile imageFile, String currentImagePath) {
        //判断是否有值,没有返回旧图片路径
        if (imageFile == null || imageFile.isEmpty()) {
            return currentImagePath;
        }
        //判断图片扩展名
        String extension = resolveAndValidateExtension(imageFile.getOriginalFilename());
        //生成新文件名
        //resolve是拼接路径
        //先拼一个projects后缀
        Path projectUploadPath = uploadRootPath.resolve(PROJECT_UPLOAD_SUBDIR);
        //随机一个文件名
        String filename = UUID.randomUUID().toString().replace("-", "") + extension;
        //最后拼一起，变成根目录/projects/随机文件名.jpg
        Path targetFile = projectUploadPath.resolve(filename).normalize();

        try {
            //创建目录
            Files.createDirectories(projectUploadPath);
            //复制文件
            //一次性声明，复制结束就自动In.close
            try (InputStream in = imageFile.getInputStream()) {
                Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);
                //replace规则是如果目标文件存在，就覆盖
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store project image", e);
        }
        //删除旧图片
        deleteByWebPath(currentImagePath);
        return "/uploads/" + PROJECT_UPLOAD_SUBDIR + "/" + filename;
    }

    @Override
    public void deleteByWebPath(String webPath) {
        //判断是否有值,没有返回
        if (!StringUtils.hasText(webPath) || !webPath.startsWith("/uploads/")) {
            return;
        }
        //处理成相对路径
        String relative = webPath.substring("/uploads/".length());
        //再拼成真实磁盘路径
        Path target = uploadRootPath.resolve(relative).normalize();
        //normalize()是规范化路径，去掉多余的斜杠和点目录
        //防止路径穿越
        if (!target.startsWith(uploadRootPath)) {
            return;
        }

        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // ignore cleanup failures
        }
    }

    private String resolveAndValidateExtension(String originalFilename) {
        if (!StringUtils.hasText(originalFilename)) {
            throw new IllegalArgumentException("Image file name is required");
        }
        String normalized = originalFilename.toLowerCase(Locale.ROOT);
        int index = normalized.lastIndexOf('.');
        if (index < 0) {
            throw new IllegalArgumentException("Image extension is missing");
        }
        String ext = normalized.substring(index);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Unsupported image format: " + ext);
        }
        return ext;
    }
}
