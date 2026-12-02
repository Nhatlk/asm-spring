package com.edu.project.service.file;


import org.springframework.web.multipart.MultipartFile;
import java.io.File;

public interface FileService {
    File save(MultipartFile file, String folder);
    byte[] read(String name, String folder);
}