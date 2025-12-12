package org.delcom.app.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.delcom.app.configs.AuthContext;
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
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.lenient;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class FertilizerControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private FertilizerService fertilizerService;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private AuthContext authContext;

    private FertilizerController fertilizerController;

    private User testUser;
    private Fertilizer testFertilizer;

    @BeforeEach
    void setUp() {
        // Setup ObjectMapper - tidak perlu config khusus untuk test ini
        objectMapper = new ObjectMapper();

        fertilizerController = new FertilizerController(fertilizerService, fileStorageService);
        fertilizerController.authContext = authContext;

        mockMvc = MockMvcBuilders.standaloneSetup(fertilizerController).build();

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");

        testFertilizer = new Fertilizer();
        testFertilizer.setId(UUID.randomUUID());
        testFertilizer.setName("Pupuk Urea");
        testFertilizer.setType("Organik");
        testFertilizer.setStock(100);
        testFertilizer.setPrice(50000.0);
        testFertilizer.setSupplier("PT Pertani");
        testFertilizer.setExpiryDate(LocalDate.now().plusMonths(6));
        testFertilizer.setDescription("Pupuk untuk tanaman padi");

        // Gunakan lenient() untuk mock yang tidak selalu digunakan
        lenient().when(authContext.isAuthenticated()).thenReturn(true);
        lenient().when(authContext.getAuthUser()).thenReturn(testUser);
    }

    @Test
    void testCreateFertilizer_Success() throws Exception {
        MockMultipartFile imageFile = new MockMultipartFile(
                "imageFile",
                "test.jpg",
                "image/jpeg",
                "test image content".getBytes()
        );

        lenient().when(fertilizerService.createFertilizer(
                any(UUID.class), anyString(), anyString(), anyInt(),
                anyDouble(), anyString(), any(LocalDate.class), anyString()
        )).thenReturn(testFertilizer);

        lenient().when(fileStorageService.storeFile(any(), any())).thenReturn("test.jpg");

        mockMvc.perform(multipart("/api/fertilizers")
                        .file(imageFile)
                        .param("name", "Pupuk Urea")
                        .param("type", "Organik")
                        .param("stock", "100")
                        .param("price", "50000")
                        .param("supplier", "PT Pertani")
                        .param("expiryDate", "2025-06-11")
                        .param("description", "Pupuk untuk tanaman padi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Fertilizer berhasil dibuat"));
    }

    @Test
    void testCreateFertilizer_InvalidName() throws Exception {
        mockMvc.perform(multipart("/api/fertilizers")
                        .param("name", "")
                        .param("type", "Organik")
                        .param("stock", "100")
                        .param("price", "50000")
                        .param("supplier", "PT Pertani")
                        .param("expiryDate", "2025-06-11")
                        .param("description", "Pupuk untuk tanaman padi"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Nama pupuk tidak valid"));
    }

    @Test
    void testCreateFertilizer_InvalidStock() throws Exception {
        mockMvc.perform(multipart("/api/fertilizers")
                        .param("name", "Pupuk Urea")
                        .param("type", "Organik")
                        .param("stock", "-1")
                        .param("price", "50000")
                        .param("supplier", "PT Pertani")
                        .param("expiryDate", "2025-06-11")
                        .param("description", "Pupuk untuk tanaman padi"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Stok tidak valid"));
    }

    @Test
    void testCreateFertilizer_Unauthenticated() throws Exception {
        lenient().when(authContext.isAuthenticated()).thenReturn(false);

        mockMvc.perform(multipart("/api/fertilizers")
                        .param("name", "Pupuk Urea")
                        .param("type", "Organik")
                        .param("stock", "100")
                        .param("price", "50000")
                        .param("supplier", "PT Pertani")
                        .param("expiryDate", "2025-06-11")
                        .param("description", "Pupuk untuk tanaman padi"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("User tidak terautentikasi"));
    }

    @Test
    void testGetAllFertilizers_Success() throws Exception {
        List<Fertilizer> fertilizers = Arrays.asList(testFertilizer);
        lenient().when(fertilizerService.getAllFertilizers(any(UUID.class), isNull())).thenReturn(fertilizers);

        mockMvc.perform(get("/api/fertilizers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Daftar fertilizer berhasil diambil"))
                .andExpect(jsonPath("$.data.fertilizers").isArray());
    }

    @Test
    void testGetAllFertilizers_WithSearch() throws Exception {
        List<Fertilizer> fertilizers = Arrays.asList(testFertilizer);
        lenient().when(fertilizerService.getAllFertilizers(any(UUID.class), eq("Urea"))).thenReturn(fertilizers);

        mockMvc.perform(get("/api/fertilizers")
                        .param("search", "Urea"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.fertilizers").isArray());
    }

    @Test
    void testGetFertilizerById_Success() throws Exception {
        UUID id = testFertilizer.getId();
        lenient().when(fertilizerService.getFertilizerById(any(UUID.class), eq(id))).thenReturn(testFertilizer);

        mockMvc.perform(get("/api/fertilizers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.fertilizer.name").value("Pupuk Urea"));
    }

    @Test
    void testGetFertilizerById_NotFound() throws Exception {
        UUID id = UUID.randomUUID();
        lenient().when(fertilizerService.getFertilizerById(any(UUID.class), eq(id))).thenReturn(null);

        mockMvc.perform(get("/api/fertilizers/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Fertilizer tidak ditemukan"));
    }

    @Test
    void testUpdateFertilizer_Success() throws Exception {
        UUID id = testFertilizer.getId();
        lenient().when(fertilizerService.updateFertilizer(
                any(UUID.class), eq(id), anyString(), anyString(), anyInt(),
                anyDouble(), anyString(), any(LocalDate.class), anyString()
        )).thenReturn(testFertilizer);

        // Gunakan Map untuk request body tanpa serialize Fertilizer object
        String jsonRequest = String.format(
            "{\"name\":\"%s\",\"type\":\"%s\",\"stock\":%d,\"price\":%f,\"supplier\":\"%s\",\"expiryDate\":\"%s\",\"description\":\"%s\"}",
            testFertilizer.getName(),
            testFertilizer.getType(),
            testFertilizer.getStock(),
            testFertilizer.getPrice(),
            testFertilizer.getSupplier(),
            testFertilizer.getExpiryDate().toString(),
            testFertilizer.getDescription()
        );

        mockMvc.perform(put("/api/fertilizers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Fertilizer berhasil diperbarui"));
    }

    @Test
    void testUpdateFertilizer_InvalidPrice() throws Exception {
        UUID id = testFertilizer.getId();
        
        // Buat JSON manual dengan price invalid
        String jsonRequest = String.format(
            "{\"name\":\"%s\",\"type\":\"%s\",\"stock\":%d,\"price\":%f,\"supplier\":\"%s\",\"expiryDate\":\"%s\",\"description\":\"%s\"}",
            testFertilizer.getName(),
            testFertilizer.getType(),
            testFertilizer.getStock(),
            -100.0, // Invalid price
            testFertilizer.getSupplier(),
            testFertilizer.getExpiryDate().toString(),
            testFertilizer.getDescription()
        );

        mockMvc.perform(put("/api/fertilizers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Harga tidak valid"));
    }

    @Test
    void testUpdateFertilizer_NotFound() throws Exception {
        UUID id = testFertilizer.getId();
        
        lenient().when(fertilizerService.updateFertilizer(
                any(UUID.class), eq(id), anyString(), anyString(), anyInt(),
                anyDouble(), anyString(), any(LocalDate.class), anyString()
        )).thenReturn(null);

        // Buat JSON manual
        String jsonRequest = String.format(
            "{\"name\":\"%s\",\"type\":\"%s\",\"stock\":%d,\"price\":%f,\"supplier\":\"%s\",\"expiryDate\":\"%s\",\"description\":\"%s\"}",
            testFertilizer.getName(),
            testFertilizer.getType(),
            testFertilizer.getStock(),
            testFertilizer.getPrice(),
            testFertilizer.getSupplier(),
            testFertilizer.getExpiryDate().toString(),
            testFertilizer.getDescription()
        );

        mockMvc.perform(put("/api/fertilizers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Fertilizer tidak ditemukan"));
    }

    @Test
    void testDeleteFertilizer_Success() throws Exception {
        UUID id = testFertilizer.getId();
        lenient().when(fertilizerService.deleteFertilizer(any(UUID.class), eq(id))).thenReturn(true);

        mockMvc.perform(delete("/api/fertilizers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Fertilizer berhasil dihapus"));
    }

    @Test
    void testDeleteFertilizer_NotFound() throws Exception {
        UUID id = UUID.randomUUID();
        lenient().when(fertilizerService.deleteFertilizer(any(UUID.class), eq(id))).thenReturn(false);

        mockMvc.perform(delete("/api/fertilizers/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Fertilizer tidak ditemukan"));
    }

    @Test
    void testGetStatistics_Success() throws Exception {
        lenient().when(fertilizerService.getTotalStockValue(any(UUID.class))).thenReturn(5000000.0);
        lenient().when(fertilizerService.getTotalStock(any(UUID.class))).thenReturn(1000L);
        lenient().when(fertilizerService.getLowStockFertilizers(any(UUID.class))).thenReturn(Arrays.asList());
        lenient().when(fertilizerService.getExpiringSoonFertilizers(any(UUID.class))).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/fertilizers/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.totalValue").value(5000000.0))
                .andExpect(jsonPath("$.data.totalStock").value(1000))
                .andExpect(jsonPath("$.data.lowStockCount").value(0))
                .andExpect(jsonPath("$.data.expiringSoonCount").value(0));
    }
}