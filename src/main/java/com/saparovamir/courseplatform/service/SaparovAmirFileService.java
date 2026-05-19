package com.saparovamir.courseplatform.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface SaparovAmirFileService {
    String uploadFile(MultipartFile file, String subfolder);

    Resource downloadFile(String filePath);

    void deleteFile(String filePath);
}

