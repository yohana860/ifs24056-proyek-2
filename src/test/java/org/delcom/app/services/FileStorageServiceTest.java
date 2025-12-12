package org.delcom.app.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile; // Import interface ini

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*; // Penting: Import Mockito

class FileStorageServiceTest {

    private FileStorageService fileStorageService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        fileStorageService = new FileStorageService(tempDir.toString());
    }

    // -------------------------------------------------------------------------
    // 1. TEST CONSTRUCTOR (Menutup Merah Catch Block)
    // -------------------------------------------------------------------------
    @Test
    @DisplayName("Constructor: Gagal buat folder")
    void testConstructor_Fail() throws IOException {
        File blockingFile = new File(tempDir.toFile(), "blocker");
        blockingFile.createNewFile();
        
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            new FileStorageService(blockingFile.getAbsolutePath());
        });
        assertTrue(ex.getMessage().contains("Could not create"));
    }

    // -------------------------------------------------------------------------
    // 2. TEST STORE FILE (Fix Bagian Merah NULL & EMPTY)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("storeFile: Nama File NULL (SOLUSI MERAH)")
    void testStoreFile_NullName() {
        // SOLUSI UTAMA: Gunakan Mockito untuk MEMAKSA getOriginalFilename() return NULL
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn(null);

        UUID uuid = UUID.randomUUID();

        // Sekarang baris 'if (originalFileName == null)' pasti tereksekusi (True)
        IOException ex = assertThrows(IOException.class, () -> fileStorageService.storeFile(file, uuid));
        assertEquals("Invalid file name", ex.getMessage());
    }

    @Test
    @DisplayName("storeFile: Nama File KOSONG")
    void testStoreFile_EmptyName() {
        // Untuk string kosong, MockMultipartFile biasa masih aman
        MockMultipartFile file = new MockMultipartFile(
                "file", "", "image/png", "data".getBytes());
        UUID uuid = UUID.randomUUID();

        IOException ex = assertThrows(IOException.class, () -> fileStorageService.storeFile(file, uuid));
        assertEquals("Invalid file name", ex.getMessage());
    }

    @Test
    @DisplayName("storeFile: Path Traversal")
    void testStoreFile_PathTraversal() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "../hack.sh", "text/plain", "data".getBytes());
        UUID uuid = UUID.randomUUID();

        IOException ex = assertThrows(IOException.class, () -> fileStorageService.storeFile(file, uuid));
        assertTrue(ex.getMessage().contains("Invalid file path"));
    }

    @Test
    @DisplayName("storeFile: Sukses Normal")
    void testStoreFile_SuccessNormal() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "foto.jpg", "image/jpeg", "content".getBytes());
        
        String res = fileStorageService.storeFile(file, UUID.randomUUID());
        
        assertTrue(res.endsWith(".jpg"));
        assertTrue(Files.exists(tempDir.resolve(res)));
    }

    @Test
    @DisplayName("storeFile: Sukses TANPA Ekstensi")
    void testStoreFile_NoExtension() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "README", "text/plain", "content".getBytes());
        
        String res = fileStorageService.storeFile(file, UUID.randomUUID());
        
        assertFalse(res.contains("."));
        assertTrue(Files.exists(tempDir.resolve(res)));
    }

    // -------------------------------------------------------------------------
    // 3. TEST DELETE & LOAD
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("deleteFile: Sukses Hapus")
    void testDeleteFile_Success() throws IOException {
        String name = "sampah.txt";
        Files.createFile(tempDir.resolve(name));
        assertTrue(fileStorageService.deleteFile(name));
    }

    @Test
    @DisplayName("deleteFile: Gagal karena IOException")
    void testDeleteFile_IOException() throws IOException {
        String dirName = "folder_isi";
        Path p = tempDir.resolve(dirName);
        Files.createDirectories(p);
        Files.createFile(p.resolve("kunci.txt"));

        assertFalse(fileStorageService.deleteFile(dirName));
    }
    
    @Test
    void testDeleteFile_NotFound() {
        assertFalse(fileStorageService.deleteFile("ga_ada.txt"));
    }

    @Test
    void testLoadFile() {
        assertNotNull(fileStorageService.loadFile("test.jpg"));
    }
}