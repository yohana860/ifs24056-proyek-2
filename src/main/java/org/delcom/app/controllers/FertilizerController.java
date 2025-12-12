package org.delcom.app.controllers;

import org.delcom.app.configs.AuthContext;
import org.delcom.app.configs.ApiResponse;
import org.delcom.app.entities.Fertilizer;
import org.delcom.app.entities.User;
import org.delcom.app.services.FertilizerService;
import org.delcom.app.services.FileStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class FertilizerControllerTest {

    private MockMvc mockMvc;

    @Mock private FertilizerService fertilizerService;
    @Mock private FileStorageService fileStorageService;
    @Mock private AuthContext authContext;

    private FertilizerController fertilizerController;
    private User testUser;
    private Fertilizer testFertilizer;

    @BeforeEach
    void setUp() {
        fertilizerController = new FertilizerController(fertilizerService, fileStorageService);
        fertilizerController.authContext = authContext;
        mockMvc = MockMvcBuilders.standaloneSetup(fertilizerController).build();

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setName("Test User");

        testFertilizer = new Fertilizer();
        testFertilizer.setId(UUID.randomUUID());
        testFertilizer.setName("Pupuk Urea");
        
        // Default lenient setup
        lenient().when(authContext.isAuthenticated()).thenReturn(true);
        lenient().when(authContext.getAuthUser()).thenReturn(testUser);
    }

    // ... (Test Create Success & Exception tetap sama, tidak perlu diubah) ...

    @Test
    void testCreateFertilizer_Success_WithImage() throws Exception {
        MockMultipartFile imageFile = new MockMultipartFile("imageFile", "test.jpg", "image/jpeg", "content".getBytes());
        when(fertilizerService.createFertilizer(any(), anyString(), anyString(), anyInt(), anyDouble(), anyString(), any(), anyString())).thenReturn(testFertilizer);
        when(fileStorageService.storeFile(any(), any())).thenReturn("test.jpg");

        mockMvc.perform(multipart("/api/fertilizers")
                        .file(imageFile)
                        .param("name", "Pupuk")
                        .param("type", "Organik")
                        .param("stock", "10")
                        .param("price", "100")
                        .param("supplier", "PT A")
                        .param("expiryDate", "2025-01-01")
                        .param("description", "Desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    void testCreateFertilizer_Unauthenticated() throws Exception {
        // PERBAIKAN: Set Auth False
        when(authContext.isAuthenticated()).thenReturn(false);

        // PERBAIKAN: Kirim semua parameter agar tidak kena 400 Bad Request dari Spring Validation
        mockMvc.perform(multipart("/api/fertilizers")
                        .param("name", "Pupuk")
                        .param("type", "Organik")
                        .param("stock", "10")
                        .param("price", "100")
                        .param("supplier", "PT A")
                        .param("expiryDate", "2025-01-01")
                        .param("description", "Desc"))
                .andExpect(status().isForbidden()) // Sekarang kita akan dapat 403
                .andExpect(jsonPath("$.message").value("User tidak terautentikasi"));
    }

    @Test
    void testCreateFertilizer_Validations() throws Exception {
        // PERBAIKAN: Pastikan Auth True agar validasi input controller yang dieksekusi
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);

        performCreateValidation("name", "", "Nama pupuk tidak valid");
        performCreateValidation("type", "", "Tipe pupuk tidak valid");
        performCreateValidation("stock", "-1", "Stok tidak valid");
        performCreateValidation("price", "0", "Harga tidak valid");
        performCreateValidation("supplier", "", "Supplier tidak valid");
        performCreateValidation("expiryDate", "", "Tanggal kadaluarsa tidak valid");
        performCreateValidation("description", "", "Deskripsi tidak valid");
    }

    private void performCreateValidation(String param, String value, String expectedMsg) throws Exception {
        var request = multipart("/api/fertilizers")
                .param("name", "Valid Name")
                .param("type", "Valid Type")
                .param("stock", "10")
                .param("price", "100")
                .param("supplier", "Valid Supplier")
                .param("expiryDate", "2025-01-01")
                .param("description", "Valid Desc");

        // Timpa parameter yang sedang diuji
        if (value != null) {
            request.param(param, value);
        }

        mockMvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(expectedMsg));
    }

    // ... (Sisa method GET, PUT, DELETE tetap sama, pastikan copy paste dari jawaban sebelumnya) ...
    // Untuk mempersingkat, pastikan method testGetAll, testUpdate, dll ada di sini.
    
    @Test
    void testGetAllFertilizers_Success() throws Exception {
        when(fertilizerService.getAllFertilizers(any(), any())).thenReturn(List.of(testFertilizer));
        mockMvc.perform(get("/api/fertilizers"))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateFertilizer_Success() throws Exception {
        when(fertilizerService.updateFertilizer(any(), any(), anyString(), anyString(), anyInt(), anyDouble(), anyString(), any(), anyString()))
                .thenReturn(testFertilizer);

        String jsonReq = "{\"name\":\"U\",\"type\":\"T\",\"stock\":1,\"price\":1.0,\"supplier\":\"S\",\"expiryDate\":\"2025-01-01\",\"description\":\"D\"}";
        
        mockMvc.perform(put("/api/fertilizers/" + testFertilizer.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonReq))
                .andExpect(status().isOk());
    }
    
    @Test
    void testDeleteFertilizer_Success() throws Exception {
        when(fertilizerService.deleteFertilizer(any(), any())).thenReturn(true);
        mockMvc.perform(delete("/api/fertilizers/" + testFertilizer.getId()))
                .andExpect(status().isOk());
    }

    @Test
    void testGetStatistics_Success() throws Exception {
        when(fertilizerService.getTotalStockValue(any())).thenReturn(100.0);
        when(fertilizerService.getTotalStock(any())).thenReturn(10L);
        when(fertilizerService.getLowStockFertilizers(any())).thenReturn(Collections.emptyList());
        when(fertilizerService.getExpiringSoonFertilizers(any())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/fertilizers/stats"))
                .andExpect(status().isOk());
    }
}