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

    /**
     * Menyimpan file upload
     * 
     * @param file MultipartFile yang akan disimpan
     * @param fertilizerId UUID fertilizer sebagai prefix nama file
     * @return Nama file yang disimpan
     * @throws IOException jika terjadi error saat menyimpan file
     */
    public String storeFile(MultipartFile file, UUID fertilizerId) throws IOException {
        // Normalize file name
        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || originalFileName.isEmpty()) {
            throw new IOException("Invalid file name");
        }

        // Ambil extension
        String extension = "";
        int dotIndex = originalFileName.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = originalFileName.substring(dotIndex);
        }

        // Generate unique filename: fertilizerId_timestamp.extension
        String fileName = fertilizerId + "_" + System.currentTimeMillis() + extension;

        // Check if file contains invalid characters
        if (fileName.contains("..")) {
            throw new IOException("Invalid file path: " + fileName);
        }

        // Copy file to target location
        Path targetLocation = this.fileStorageLocation.resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }

    /**
     * Load file dari storage
     * 
     * @param fileName Nama file yang akan di-load
     * @return Path ke file
     */
    public Path loadFile(String fileName) {
        return fileStorageLocation.resolve(fileName).normalize();
    }

    /**
     * Hapus file dari storage
     * 
     * @param fileName Nama file yang akan dihapus
     * @return true jika berhasil, false jika gagal
     */
    public boolean deleteFile(String fileName) {
        try {
            Path filePath = fileStorageLocation.resolve(fileName).normalize();
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            return false;
        }
    }
}