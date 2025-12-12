package org.delcom.app.controllers;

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

        lenient().when(authContext.isAuthenticated()).thenReturn(true);
        lenient().when(authContext.getAuthUser()).thenReturn(testUser);
    }

    // ==================== CREATE TESTS ====================
    
    @Test
    void testCreate_Success_WithImage() throws Exception {
        MockMultipartFile img = new MockMultipartFile("imageFile", "t.jpg", "image/jpeg", "img".getBytes());
        when(fertilizerService.createFertilizer(any(), anyString(), anyString(), anyInt(), anyDouble(), anyString(), any(), anyString())).thenReturn(testFertilizer);
        when(fileStorageService.storeFile(any(), any())).thenReturn("t.jpg");

        mockMvc.perform(multipart("/api/fertilizers").file(img)
                .param("name", "Urea").param("type", "Org").param("stock", "100")
                .param("price", "50000").param("supplier", "PT").param("expiryDate", "2025-06-11")
                .param("description", "Desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        verify(fileStorageService).storeFile(any(), any());
        verify(fertilizerService).updateImage(any(), anyString());
    }

    @Test
    void testCreate_Success_NoImage() throws Exception {
        when(fertilizerService.createFertilizer(any(), anyString(), anyString(), anyInt(), anyDouble(), anyString(), any(), anyString())).thenReturn(testFertilizer);

        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "Urea").param("type", "Org").param("stock", "100")
                .param("price", "50000").param("supplier", "PT").param("expiryDate", "2025-06-11")
                .param("description", "Desc"))
                .andExpect(status().isOk());

        verify(fileStorageService, never()).storeFile(any(), any());
    }

    @Test
    void testCreate_Success_EmptyImage() throws Exception {
        MockMultipartFile empty = new MockMultipartFile("imageFile", "t.jpg", "image/jpeg", new byte[0]);
        when(fertilizerService.createFertilizer(any(), anyString(), anyString(), anyInt(), anyDouble(), anyString(), any(), anyString())).thenReturn(testFertilizer);

        mockMvc.perform(multipart("/api/fertilizers").file(empty)
                .param("name", "Urea").param("type", "Org").param("stock", "100")
                .param("price", "50000").param("supplier", "PT").param("expiryDate", "2025-06-11")
                .param("description", "Desc"))
                .andExpect(status().isOk());

        verify(fileStorageService, never()).storeFile(any(), any());
    }

    @Test
    void testCreate_InvalidName_Empty() throws Exception {
        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "").param("type", "Org").param("stock", "100").param("price", "50000")
                .param("supplier", "PT").param("expiryDate", "2025-06-11").param("description", "Desc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Nama pupuk tidak valid"));
    }

    @Test
    void testCreate_InvalidType_Empty() throws Exception {
        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "U").param("type", "").param("stock", "100").param("price", "50000")
                .param("supplier", "PT").param("expiryDate", "2025-06-11").param("description", "Desc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tipe pupuk tidak valid"));
    }

    @Test
    void testCreate_InvalidStock_Negative() throws Exception {
        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "U").param("type", "O").param("stock", "-1").param("price", "50000")
                .param("supplier", "PT").param("expiryDate", "2025-06-11").param("description", "Desc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Stok tidak valid"));
    }

    @Test
    void testCreate_InvalidPrice_Zero() throws Exception {
        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "U").param("type", "O").param("stock", "100").param("price", "0")
                .param("supplier", "PT").param("expiryDate", "2025-06-11").param("description", "Desc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Harga tidak valid"));
    }

    @Test
    void testCreate_InvalidPrice_Negative() throws Exception {
        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "U").param("type", "O").param("stock", "100").param("price", "-100")
                .param("supplier", "PT").param("expiryDate", "2025-06-11").param("description", "Desc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Harga tidak valid"));
    }

    @Test
    void testCreate_InvalidSupplier_Empty() throws Exception {
        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "U").param("type", "O").param("stock", "100").param("price", "50000")
                .param("supplier", "").param("expiryDate", "2025-06-11").param("description", "Desc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Supplier tidak valid"));
    }

    @Test
    void testCreate_InvalidExpiryDate_Empty() throws Exception {
        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "U").param("type", "O").param("stock", "100").param("price", "50000")
                .param("supplier", "PT").param("expiryDate", "").param("description", "Desc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tanggal kadaluarsa tidak valid"));
    }

    @Test
    void testCreate_InvalidDescription_Empty() throws Exception {
        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "U").param("type", "O").param("stock", "100").param("price", "50000")
                .param("supplier", "PT").param("expiryDate", "2025-06-11").param("description", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Deskripsi tidak valid"));
    }

    @Test
    void testCreate_Unauthenticated() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);

        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "U").param("type", "O").param("stock", "100").param("price", "50000")
                .param("supplier", "PT").param("expiryDate", "2025-06-11").param("description", "Desc"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("User tidak terautentikasi"));
    }

    @Test
    void testCreate_Exception() throws Exception {
        when(fertilizerService.createFertilizer(any(), anyString(), anyString(), anyInt(), anyDouble(), anyString(), any(), anyString()))
                .thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(multipart("/api/fertilizers")
                .param("name", "U").param("type", "O").param("stock", "100").param("price", "50000")
                .param("supplier", "PT").param("expiryDate", "2025-06-11").param("description", "Desc"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Error: DB error"));
    }

    // ==================== GET ALL TESTS ====================
    
    @Test
    void testGetAll_Success() throws Exception {
        when(fertilizerService.getAllFertilizers(any(), isNull())).thenReturn(Arrays.asList(testFertilizer));

        mockMvc.perform(get("/api/fertilizers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    void testGetAll_WithSearch() throws Exception {
        when(fertilizerService.getAllFertilizers(any(), eq("Urea"))).thenReturn(Arrays.asList(testFertilizer));

        mockMvc.perform(get("/api/fertilizers").param("search", "Urea"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAll_Unauthenticated() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);

        mockMvc.perform(get("/api/fertilizers"))
                .andExpect(status().isForbidden());
    }

    // ==================== GET BY ID TESTS ====================
    
    @Test
    void testGetById_Success() throws Exception {
        UUID id = testFertilizer.getId();
        when(fertilizerService.getFertilizerById(any(), eq(id))).thenReturn(testFertilizer);

        mockMvc.perform(get("/api/fertilizers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fertilizer.name").value("Pupuk Urea"));
    }

    @Test
    void testGetById_NotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(fertilizerService.getFertilizerById(any(), eq(id))).thenReturn(null);

        mockMvc.perform(get("/api/fertilizers/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Fertilizer tidak ditemukan"));
    }

    @Test
    void testGetById_Unauthenticated() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);

        mockMvc.perform(get("/api/fertilizers/{id}", UUID.randomUUID()))
                .andExpect(status().isForbidden());
    }

    // ==================== UPDATE TESTS ====================
    
    @Test
    void testUpdate_Success() throws Exception {
        UUID id = testFertilizer.getId();
        when(fertilizerService.updateFertilizer(any(), eq(id), anyString(), anyString(), anyInt(), anyDouble(), anyString(), any(), anyString()))
                .thenReturn(testFertilizer);

        String json = "{\"name\":\"Urea\",\"type\":\"Org\",\"stock\":100,\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", id).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Fertilizer berhasil diperbarui"));
    }

    @Test
    void testUpdate_InvalidName_Null() throws Exception {
        String json = "{\"type\":\"Org\",\"stock\":100,\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Nama pupuk tidak valid"));
    }

    @Test
    void testUpdate_InvalidName_Empty() throws Exception {
        String json = "{\"name\":\"\",\"type\":\"Org\",\"stock\":100,\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Nama pupuk tidak valid"));
    }

    @Test
    void testUpdate_InvalidType_Null() throws Exception {
        String json = "{\"name\":\"U\",\"stock\":100,\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tipe pupuk tidak valid"));
    }

    @Test
    void testUpdate_InvalidType_Empty() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"\",\"stock\":100,\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tipe pupuk tidak valid"));
    }

    @Test
    void testUpdate_InvalidStock_Null() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"O\",\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Stok tidak valid"));
    }

    @Test
    void testUpdate_InvalidStock_Negative() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":-1,\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Stok tidak valid"));
    }

    @Test
    void testUpdate_InvalidPrice_Null() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":100,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Harga tidak valid"));
    }

    @Test
    void testUpdate_InvalidPrice_Zero() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":100,\"price\":0.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Harga tidak valid"));
    }

    @Test
    void testUpdate_InvalidPrice_Negative() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":100,\"price\":-100.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Harga tidak valid"));
    }

    @Test
    void testUpdate_InvalidSupplier_Null() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":100,\"price\":50000.0,\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Supplier tidak valid"));
    }

    @Test
    void testUpdate_InvalidSupplier_Empty() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":100,\"price\":50000.0,\"supplier\":\"\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Supplier tidak valid"));
    }

    @Test
    void testUpdate_InvalidExpiryDate_Null() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":100,\"price\":50000.0,\"supplier\":\"PT\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tanggal kadaluarsa tidak valid"));
    }

    @Test
    void testUpdate_InvalidDescription_Null() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":100,\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Deskripsi tidak valid"));
    }

    @Test
    void testUpdate_InvalidDescription_Empty() throws Exception {
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":100,\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Deskripsi tidak valid"));
    }

    @Test
    void testUpdate_Unauthenticated() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":100,\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isForbidden());
    }

    @Test
    void testUpdate_NotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(fertilizerService.updateFertilizer(any(), eq(id), anyString(), anyString(), anyInt(), anyDouble(), anyString(), any(), anyString()))
                .thenReturn(null);
        String json = "{\"name\":\"U\",\"type\":\"O\",\"stock\":100,\"price\":50000.0,\"supplier\":\"PT\",\"expiryDate\":\"2025-06-11\",\"description\":\"Desc\"}";

        mockMvc.perform(put("/api/fertilizers/{id}", id).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Fertilizer tidak ditemukan"));
    }

    // ==================== DELETE TESTS ====================
    
    @Test
    void testDelete_Success() throws Exception {
        UUID id = testFertilizer.getId();
        when(fertilizerService.deleteFertilizer(any(), eq(id))).thenReturn(true);

        mockMvc.perform(delete("/api/fertilizers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Fertilizer berhasil dihapus"));
    }

    @Test
    void testDelete_NotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(fertilizerService.deleteFertilizer(any(), eq(id))).thenReturn(false);

        mockMvc.perform(delete("/api/fertilizers/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Fertilizer tidak ditemukan"));
    }

    @Test
    void testDelete_Unauthenticated() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);

        mockMvc.perform(delete("/api/fertilizers/{id}", UUID.randomUUID()))
                .andExpect(status().isForbidden());
    }

    // ==================== STATISTICS TESTS ====================
    
    @Test
    void testGetStats_Success() throws Exception {
        when(fertilizerService.getTotalStockValue(any())).thenReturn(5000000.0);
        when(fertilizerService.getTotalStock(any())).thenReturn(1000L);
        when(fertilizerService.getLowStockFertilizers(any())).thenReturn(Arrays.asList());
        when(fertilizerService.getExpiringSoonFertilizers(any())).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/fertilizers/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalValue").value(5000000.0))
                .andExpect(jsonPath("$.data.totalStock").value(1000));
    }

    @Test
    void testGetStats_Unauthenticated() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);

        mockMvc.perform(get("/api/fertilizers/stats"))
                .andExpect(status().isForbidden());
    }
}