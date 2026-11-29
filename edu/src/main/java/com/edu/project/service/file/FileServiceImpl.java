package com.edu.project.service.file;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FileServiceImpl implements FileService {

    @Override
    public File save(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            // Tạo thư mục uploads/<folder> tại gốc dự án nếu chưa tồn tại
            Path dirPath = Paths.get("uploads", folder).toAbsolutePath();
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            // Đổi tên file kèm timestamp để tránh trùng tên khi nhiều người upload
            String uniqueFilename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            File destFile = dirPath.resolve(uniqueFilename).toFile();

            // Dùng transferTo() theo đúng chuẩn MultipartFile API của Spring
            file.transferTo(destFile);
            return destFile;
        } catch (IOException e) {
            throw new RuntimeException("Lỗi lưu tệp đính kèm: " + e.getMessage(), e);
        }
    }

    @Override
    public byte[] read(String name, String folder) {
        try {
            Path filePath = Paths.get("uploads", folder, name).toAbsolutePath();
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Không thể đọc tệp: " + name, e);
        }
    }
}
