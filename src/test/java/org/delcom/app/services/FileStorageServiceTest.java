// package org.delcom.app.services;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.io.TempDir;
// import org.springframework.mock.web.MockMultipartFile;
// import org.springframework.web.multipart.MultipartFile;

// import java.io.IOException;
// import java.nio.file.Files;
// import java.nio.file.Path;
// import java.util.UUID;

// import static org.junit.jupiter.api.Assertions.*;

// class FileStorageServiceTest {

//     @TempDir
//     Path tempDir;

//     private FileStorageService fileStorageService;
//     private UUID fertilizerId;

//     @BeforeEach
//     void setUp() {
//         fileStorageService = new FileStorageService(tempDir.toString());
//         fertilizerId = UUID.randomUUID();
//     }

//     @Test
//     void testStoreFile_Success() throws IOException {
//         MockMultipartFile file = new MockMultipartFile(
//                 "file",
//                 "test.jpg",
//                 "image/jpeg",
//                 "test image content".getBytes()
//         );

//         String fileName = fileStorageService.storeFile(file, fertilizerId);

//         assertNotNull(fileName);
//         assertTrue(fileName.contains(fertilizerId.toString()));
//         assertTrue(fileName.endsWith(".jpg"));
        
//         // Verify file exists
//         Path storedFilePath = fileStorageService.loadFile(fileName);
//         assertTrue(Files.exists(storedFilePath));
//     }

//     @Test
//     void testStoreFile_NullFileName() {
//         MockMultipartFile file = new MockMultipartFile(
//                 "file",
//                 null,
//                 "image/jpeg",
//                 "test content".getBytes()
//         );

//         assertThrows(IOException.class, () -> {
//             fileStorageService.storeFile(file, fertilizerId);
//         });
//     }

//     @Test
//     void testStoreFile_EmptyFileName() {
//         MockMultipartFile file = new MockMultipartFile(
//                 "file",
//                 "",
//                 "image/jpeg",
//                 "test content".getBytes()
//         );

//         assertThrows(IOException.class, () -> {
//             fileStorageService.storeFile(file, fertilizerId);
//         });
//     }

//     @Test
//     void testStoreFile_InvalidPath() {
//         MockMultipartFile file = new MockMultipartFile(
//                 "file",
//                 "../test.jpg",
//                 "image/jpeg",
//                 "test content".getBytes()
//         );

//         assertThrows(IOException.class, () -> {
//             fileStorageService.storeFile(file, fertilizerId);
//         });
//     }

//     @Test
//     void testStoreFile_WithoutExtension() throws IOException {
//         MockMultipartFile file = new MockMultipartFile(
//                 "file",
//                 "testfile",
//                 "application/octet-stream",
//                 "test content".getBytes()
//         );

//         String fileName = fileStorageService.storeFile(file, fertilizerId);

//         assertNotNull(fileName);
//         assertTrue(fileName.contains(fertilizerId.toString()));
//         // Should still create file even without extension
//     }

//     @Test
//     void testLoadFile_Success() throws IOException {
//         // First, store a file
//         MockMultipartFile file = new MockMultipartFile(
//                 "file",
//                 "test.jpg",
//                 "image/jpeg",
//                 "test content".getBytes()
//         );
//         String fileName = fileStorageService.storeFile(file, fertilizerId);

//         // Then load it
//         Path loadedPath = fileStorageService.loadFile(fileName);

//         assertNotNull(loadedPath);
//         assertTrue(Files.exists(loadedPath));
//         assertEquals("test content", Files.readString(loadedPath));
//     }

//     @Test
//     void testDeleteFile_Success() throws IOException {
//         // Store a file first
//         MockMultipartFile file = new MockMultipartFile(
//                 "file",
//                 "test.jpg",
//                 "image/jpeg",
//                 "test content".getBytes()
//         );
//         String fileName = fileStorageService.storeFile(file, fertilizerId);

//         // Verify file exists
//         Path filePath = fileStorageService.loadFile(fileName);
//         assertTrue(Files.exists(filePath));

//         // Delete the file
//         boolean deleted = fileStorageService.deleteFile(fileName);

//         assertTrue(deleted);
//         assertFalse(Files.exists(filePath));
//     }

//     @Test
//     void testDeleteFile_NonExistent() {
//         boolean deleted = fileStorageService.deleteFile("nonexistent.jpg");
//         assertFalse(deleted);
//     }

//     @Test
//     void testStoreFile_ReplaceExisting() throws IOException {
//         // Store first file
//         MockMultipartFile file1 = new MockMultipartFile(
//                 "file",
//                 "test.jpg",
//                 "image/jpeg",
//                 "original content".getBytes()
//         );
//         String fileName1 = fileStorageService.storeFile(file1, fertilizerId);

//         // Store second file with same fertilizer ID (will have different timestamp)
//         Thread.sleep(10); // Small delay to ensure different timestamp
//         MockMultipartFile file2 = new MockMultipartFile(
//                 "file",
//                 "test.jpg",
//                 "image/jpeg",
//                 "new content".getBytes()
//         );
//         String fileName2 = fileStorageService.storeFile(file2, fertilizerId);

//         // Both files should exist (different names due to timestamp)
//         assertNotEquals(fileName1, fileName2);
//         assertTrue(Files.exists(fileStorageService.loadFile(fileName1)));
//         assertTrue(Files.exists(fileStorageService.loadFile(fileName2)));
//     }

//     @Test
//     void testStoreFile_DifferentExtensions() throws IOException {
//         MockMultipartFile jpgFile = new MockMultipartFile(
//                 "file",
//                 "image.jpg",
//                 "image/jpeg",
//                 "jpg content".getBytes()
//         );
//         String jpgFileName = fileStorageService.storeFile(jpgFile, fertilizerId);
//         assertTrue(jpgFileName.endsWith(".jpg"));

//         MockMultipartFile pngFile = new MockMultipartFile(
//                 "file",
//                 "image.png",
//                 "image/png",
//                 "png content".getBytes()
//         );
//         UUID anotherFertilizerId = UUID.randomUUID();
//         String pngFileName = fileStorageService.storeFile(pngFile, anotherFertilizerId);
//         assertTrue(pngFileName.endsWith(".png"));
//     }
// }