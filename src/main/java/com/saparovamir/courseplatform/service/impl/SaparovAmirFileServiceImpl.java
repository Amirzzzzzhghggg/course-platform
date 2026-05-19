package com.saparovamir.courseplatform.service.impl;

import com.saparovamir.courseplatform.exception.SaparovAmirFileStorageException;
import com.saparovamir.courseplatform.service.SaparovAmirFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
public class SaparovAmirFileServiceImpl implements SaparovAmirFileService {
    private final Path rootDir;

    public SaparovAmirFileServiceImpl(@Value("${file.upload-dir}") String uploadDir) {
        this.rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public String uploadFile(MultipartFile file, String subfolder) {
        if (file == null || file.isEmpty()) {
            throw new SaparovAmirFileStorageException("File is empty");
        }
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + (extension == null ? "" : "." + extension);
        Path targetDir = rootDir.resolve(subfolder).normalize();
        try {
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(filename);
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
            log.info("File uploaded: {}", targetFile);
            return subfolder + "/" + filename;
        } catch (IOException ex) {
            throw new SaparovAmirFileStorageException("Failed to store file", ex);
        }
    }

    @Override
    public Resource downloadFile(String filePath) {
        Path targetFile = rootDir.resolve(filePath).normalize();
        if (!Files.exists(targetFile)) {
            throw new SaparovAmirFileStorageException("File not found");
        }
        return new FileSystemResource(targetFile);
    }

    @Override
    public void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(rootDir.resolve(filePath).normalize());
        } catch (IOException ex) {
            throw new SaparovAmirFileStorageException("Failed to delete file", ex);
        }
    }
}

