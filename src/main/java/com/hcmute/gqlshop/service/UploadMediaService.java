package com.hcmute.gqlshop.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.apache.commons.io.FilenameUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hcmute.gqlshop.config.MediaDirProperties;

@Service
public class UploadMediaService {

    private final Path storagePath;

    public UploadMediaService(MediaDirProperties props) {
        this.storagePath = Paths.get(props.getUploadDir()).toAbsolutePath().normalize();
    }

    public void initDir() {
        try {
            Files.createDirectories(storagePath);
        } catch (IOException ex) {
            throw new RuntimeException("Không thể tạo thư mục upload", ex);
        }
    }

    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File upload không hợp lệ");
        }
        String ext = FilenameUtils.getExtension(file.getOriginalFilename());
        String filename = "img_" + UUID.randomUUID().toString().replace("-", "")
                + (ext != null && !ext.isBlank() ? "." + ext.toLowerCase() : "");
        Path dest = storagePath.resolve(filename).normalize();
        if (!dest.getParent().equals(storagePath)) {
            throw new SecurityException("Đường dẫn file không hợp lệ");
        }
        try {
            Files.createDirectories(storagePath);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
            }
            return filename;
        } catch (IOException ex) {
            throw new RuntimeException("Lỗi lưu file: " + ex.getMessage(), ex);
        }
    }

    public Resource load(String filename) {
        try {
            Path file = storagePath.resolve(filename).normalize();
            if (!file.startsWith(storagePath)) {
                throw new SecurityException("Không được phép truy cập ngoài thư mục lưu trữ");
            }
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new RuntimeException("Không tìm thấy file: " + filename);
        } catch (Exception ex) {
            throw new RuntimeException("Lỗi đọc file: " + filename, ex);
        }
    }
}
