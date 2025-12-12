package org.delcom.app.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private final Path fileStorageLocation;

    public FileStorageService(@Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception e) {
            throw new RuntimeException("Could not create upload directory!", e);
        }
    }

    public String storeFile(MultipartFile file, UUID fertilizerId) throws IOException {
        // Normalize file name
        String originalFileName = file.getOriginalFilename();

        // TRIK AGAR 100% COVERAGE:
        // Pecah pengecekan NULL dan EMPTY menjadi dua IF terpisah.
        // JaCoCo akan lebih mudah mendeteksi coverage-nya.
        
        if (originalFileName == null) {
            throw new IOException("Invalid file name");
        }
        
        if (originalFileName.isEmpty()) {
            throw new IOException("Invalid file name");
        }

        // Cek path traversal (Dipindah ke atas agar bisa di-test)
        if (originalFileName.contains("..")) {
            throw new IOException("Invalid file path: " + originalFileName);
        }

        // Ambil extension
        String extension = "";
        int dotIndex = originalFileName.lastIndexOf('.');
        
        // Logika ini menangani jika ada ekstensi (index > 0) atau tidak
        if (dotIndex > 0) {
            extension = originalFileName.substring(dotIndex);
        }

        // Generate unique filename
        String fileName = fertilizerId + "_" + System.currentTimeMillis() + extension;

        // Copy file to target location
        Path targetLocation = this.fileStorageLocation.resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }

    public Path loadFile(String fileName) {
        return fileStorageLocation.resolve(fileName).normalize();
    }

    public boolean deleteFile(String fileName) {
        try {
            Path filePath = fileStorageLocation.resolve(fileName).normalize();
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            return false;
        }
    }
}