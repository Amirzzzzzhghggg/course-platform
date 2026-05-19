package com.saparovamir.courseplatform.async;

import com.saparovamir.courseplatform.entity.SaparovAmirEnrollment;
import com.saparovamir.courseplatform.exception.SaparovAmirFileStorageException;
import com.saparovamir.courseplatform.exception.SaparovAmirResourceNotFoundException;
import com.saparovamir.courseplatform.repository.SaparovAmirEnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaparovAmirCertificateAsyncService {
    private final SaparovAmirEnrollmentRepository enrollmentRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Async("saparovAmirTaskExecutor")
    @Transactional
    public CompletableFuture<String> generateCertificate(Long enrollmentId) {
        SaparovAmirEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new SaparovAmirResourceNotFoundException("Enrollment not found"));
        try {
            Thread.sleep(2000);
            Path certificatesDir = Paths.get(uploadDir).resolve("certificates").toAbsolutePath().normalize();
            Files.createDirectories(certificatesDir);
            String filename = "certificate-" + enrollmentId + ".txt";
            Path filePath = certificatesDir.resolve(filename);
            Files.writeString(filePath, "Certificate for enrollment " + enrollmentId);
            enrollment.setCertificatePath("certificates/" + filename);
            log.info("Certificate generated: {}", filename);
            return CompletableFuture.completedFuture(filename);
        } catch (Exception ex) {
            throw new SaparovAmirFileStorageException("Failed to generate certificate", ex);
        }
    }
}

