package org.delcom.app.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageServiceTest {

    private FileStorageService fileStorageService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        fileStorageService = new FileStorageService(tempDir.toString());
    }

    @Test
    void testStoreFile_Success() throws IOException {
        MockMultipartFile file = new MockMultipartFile("data", "test.txt", "text/plain", "content".getBytes());
        UUID id = UUID.randomUUID();

        String storedName = fileStorageService.storeFile(file, id);

        assertTrue(storedName.contains(id.toString()));
        assertTrue(storedName.endsWith(".txt"));
        assertTrue(Files.exists(tempDir.resolve(storedName)));
    }

    // PERBAIKAN: Service melakukan rename file menggunakan UUID, sehingga input "../" diabaikan dan aman.
    // Kita ubah testnya untuk memastikan file tersimpan (sanitized) alih-alih berharap exception.
    @Test
    void testStoreFile_WithPathTraversal_ShouldSanitize() throws IOException {
        MockMultipartFile file = new MockMultipartFile("data", "../hack.txt", "text/plain", "content".getBytes());
        UUID id = UUID.randomUUID();

        String storedName = fileStorageService.storeFile(file, id);
        
        assertFalse(storedName.contains("..")); // Nama baru harus bersih
        assertTrue(Files.exists(tempDir.resolve(storedName)));
    }

    @Test
    void testDeleteFile() throws IOException {
        String fileName = "todelete.txt";
        Path file = tempDir.resolve(fileName);
        Files.createFile(file);

        boolean deleted = fileStorageService.deleteFile(fileName);
        assertTrue(deleted);
        assertFalse(Files.exists(file));
    }
}