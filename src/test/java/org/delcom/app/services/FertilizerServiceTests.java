package org.delcom.app.services;

import org.delcom.app.entities.Fertilizer;
import org.delcom.app.repositories.FertilizerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FertilizerServiceTests {

    @Mock
    private FertilizerRepository fertilizerRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private FertilizerService fertilizerService;

    private UUID userId;
    private Fertilizer testFertilizer;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        
        testFertilizer = new Fertilizer();
        testFertilizer.setId(UUID.randomUUID());
        testFertilizer.setUserId(userId);
        testFertilizer.setName("Pupuk Urea");
        testFertilizer.setType("Organik");
        testFertilizer.setStock(100);
        testFertilizer.setPrice(50000.0);
        testFertilizer.setSupplier("PT Pertani");
        testFertilizer.setExpiryDate(LocalDate.now().plusMonths(6));
        testFertilizer.setDescription("Pupuk untuk tanaman padi");
    }

    // ==================== CREATE FERTILIZER TESTS ====================
    
    @Test
    void testCreateFertilizer_Success() {
        when(fertilizerRepository.save(any(Fertilizer.class))).thenReturn(testFertilizer);

        Fertilizer result = fertilizerService.createFertilizer(
                userId, "Pupuk Urea", "Organik", 100, 50000.0,
                "PT Pertani", LocalDate.now().plusMonths(6), "Pupuk untuk tanaman padi"
        );

        assertNotNull(result);
        assertEquals("Pupuk Urea", result.getName());
        verify(fertilizerRepository).save(any(Fertilizer.class));
    }

    @Test
    void testCreateFertilizer_WithAllParameters() {
        LocalDate expiryDate = LocalDate.of(2025, 12, 31);
        when(fertilizerRepository.save(any(Fertilizer.class))).thenReturn(testFertilizer);

        Fertilizer result = fertilizerService.createFertilizer(
                userId, "NPK Fertilizer", "Kimia", 200, 75000.0,
                "CV Tani Makmur", expiryDate, "Complete fertilizer"
        );

        assertNotNull(result);
        verify(fertilizerRepository).save(any(Fertilizer.class));
    }

    // ==================== GET ALL FERTILIZERS TESTS ====================
    
    @Test
    void testGetAllFertilizers_WithoutSearch() {
        List<Fertilizer> fertilizers = Arrays.asList(testFertilizer);
        when(fertilizerRepository.findByUserId(userId)).thenReturn(fertilizers);

        List<Fertilizer> result = fertilizerService.getAllFertilizers(userId, null);

        assertEquals(1, result.size());
        verify(fertilizerRepository).findByUserId(userId);
        verify(fertilizerRepository, never()).searchFertilizers(any(), any());
    }

    @Test
    void testGetAllFertilizers_WithEmptySearch() {
        List<Fertilizer> fertilizers = Arrays.asList(testFertilizer);
        when(fertilizerRepository.findByUserId(userId)).thenReturn(fertilizers);

        List<Fertilizer> result = fertilizerService.getAllFertilizers(userId, "");

        assertEquals(1, result.size());
        verify(fertilizerRepository).findByUserId(userId);
        verify(fertilizerRepository, never()).searchFertilizers(any(), any());
    }

    @Test
    void testGetAllFertilizers_WithWhitespaceSearch() {
        List<Fertilizer> fertilizers = Arrays.asList(testFertilizer);
        when(fertilizerRepository.findByUserId(userId)).thenReturn(fertilizers);

        List<Fertilizer> result = fertilizerService.getAllFertilizers(userId, "   ");

        assertEquals(1, result.size());
        verify(fertilizerRepository).findByUserId(userId);
        verify(fertilizerRepository, never()).searchFertilizers(any(), any());
    }

    @Test
    void testGetAllFertilizers_WithValidSearch() {
        List<Fertilizer> fertilizers = Arrays.asList(testFertilizer);
        when(fertilizerRepository.searchFertilizers(userId, "Urea")).thenReturn(fertilizers);

        List<Fertilizer> result = fertilizerService.getAllFertilizers(userId, "Urea");

        assertEquals(1, result.size());
        verify(fertilizerRepository).searchFertilizers(userId, "Urea");
        verify(fertilizerRepository, never()).findByUserId(any());
    }

    @Test
    void testGetAllFertilizers_WithSearchTrimmed() {
        List<Fertilizer> fertilizers = Arrays.asList(testFertilizer);
        when(fertilizerRepository.searchFertilizers(userId, "  NPK  ")).thenReturn(fertilizers);

        List<Fertilizer> result = fertilizerService.getAllFertilizers(userId, "  NPK  ");

        assertEquals(1, result.size());
        verify(fertilizerRepository).searchFertilizers(userId, "  NPK  ");
    }

    @Test
    void testGetAllFertilizers_EmptyResult() {
        when(fertilizerRepository.findByUserId(userId)).thenReturn(Collections.emptyList());

        List<Fertilizer> result = fertilizerService.getAllFertilizers(userId, null);

        assertEquals(0, result.size());
        verify(fertilizerRepository).findByUserId(userId);
    }

    // ==================== GET FERTILIZER BY ID TESTS ====================
    
    @Test
    void testGetFertilizerById_Found() {
        UUID fertilizerId = testFertilizer.getId();
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.of(testFertilizer));

        Fertilizer result = fertilizerService.getFertilizerById(userId, fertilizerId);

        assertNotNull(result);
        assertEquals("Pupuk Urea", result.getName());
        verify(fertilizerRepository).findByIdAndUserId(fertilizerId, userId);
    }

    @Test
    void testGetFertilizerById_NotFound() {
        UUID fertilizerId = UUID.randomUUID();
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.empty());

        Fertilizer result = fertilizerService.getFertilizerById(userId, fertilizerId);

        assertNull(result);
        verify(fertilizerRepository).findByIdAndUserId(fertilizerId, userId);
    }

    // ==================== UPDATE FERTILIZER TESTS ====================
    
    @Test
    void testUpdateFertilizer_Success() {
        UUID fertilizerId = testFertilizer.getId();
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.of(testFertilizer));
        when(fertilizerRepository.save(any(Fertilizer.class))).thenReturn(testFertilizer);

        Fertilizer result = fertilizerService.updateFertilizer(
                userId, fertilizerId, "Updated Name", "Kimia", 150, 60000.0,
                "PT Baru", LocalDate.now().plusMonths(12), "Updated description"
        );

        assertNotNull(result);
        verify(fertilizerRepository).findByIdAndUserId(fertilizerId, userId);
        verify(fertilizerRepository).save(any(Fertilizer.class));
    }

    @Test
    void testUpdateFertilizer_NotFound() {
        UUID fertilizerId = UUID.randomUUID();
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.empty());

        Fertilizer result = fertilizerService.updateFertilizer(
                userId, fertilizerId, "Name", "Type", 100, 50000.0,
                "Supplier", LocalDate.now(), "Description"
        );

        assertNull(result);
        verify(fertilizerRepository).findByIdAndUserId(fertilizerId, userId);
        verify(fertilizerRepository, never()).save(any());
    }

    @Test
    void testUpdateFertilizer_AllFieldsUpdated() {
        UUID fertilizerId = testFertilizer.getId();
        Fertilizer fertilizer = new Fertilizer();
        fertilizer.setId(fertilizerId);
        fertilizer.setUserId(userId);
        
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.of(fertilizer));
        when(fertilizerRepository.save(any(Fertilizer.class))).thenReturn(fertilizer);

        String newName = "New Name";
        String newType = "New Type";
        Integer newStock = 500;
        Double newPrice = 100000.0;
        String newSupplier = "New Supplier";
        LocalDate newExpiry = LocalDate.of(2026, 12, 31);
        String newDesc = "New Description";

        Fertilizer result = fertilizerService.updateFertilizer(
                userId, fertilizerId, newName, newType, newStock, newPrice,
                newSupplier, newExpiry, newDesc
        );

        assertNotNull(result);
        verify(fertilizerRepository).save(any(Fertilizer.class));
    }

    // ==================== DELETE FERTILIZER TESTS ====================
    
    @Test
    void testDeleteFertilizer_Success_WithImage() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath("test-image.jpg");
        
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.of(testFertilizer));
        doNothing().when(fertilizerRepository).delete(any(Fertilizer.class));
        when(fileStorageService.deleteFile(anyString())).thenReturn(true);

        boolean result = fertilizerService.deleteFertilizer(userId, fertilizerId);

        assertTrue(result);
        verify(fertilizerRepository).findByIdAndUserId(fertilizerId, userId);
        verify(fertilizerRepository).delete(testFertilizer);
        verify(fileStorageService).deleteFile("test-image.jpg");
    }

    @Test
    void testDeleteFertilizer_Success_WithoutImage() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath(null);
        
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.of(testFertilizer));
        doNothing().when(fertilizerRepository).delete(any(Fertilizer.class));

        boolean result = fertilizerService.deleteFertilizer(userId, fertilizerId);

        assertTrue(result);
        verify(fertilizerRepository).delete(testFertilizer);
        verify(fileStorageService, never()).deleteFile(anyString());
    }

    @Test
    void testDeleteFertilizer_Success_WithEmptyImagePath() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath("");
        
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.of(testFertilizer));
        doNothing().when(fertilizerRepository).delete(any(Fertilizer.class));

        boolean result = fertilizerService.deleteFertilizer(userId, fertilizerId);

        assertTrue(result);
        verify(fertilizerRepository).delete(testFertilizer);
        verify(fileStorageService, never()).deleteFile(anyString());
    }

    @Test
    void testDeleteFertilizer_ImageDeleteFails() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath("test-image.jpg");
        
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.of(testFertilizer));
        doThrow(new RuntimeException("File deletion failed"))
                .when(fileStorageService).deleteFile(anyString());
        doNothing().when(fertilizerRepository).delete(any(Fertilizer.class));

        boolean result = fertilizerService.deleteFertilizer(userId, fertilizerId);

        assertTrue(result);
        verify(fertilizerRepository).delete(testFertilizer);
        verify(fileStorageService).deleteFile("test-image.jpg");
    }

    @Test
    void testDeleteFertilizer_NotFound() {
        UUID fertilizerId = UUID.randomUUID();
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.empty());

        boolean result = fertilizerService.deleteFertilizer(userId, fertilizerId);

        assertFalse(result);
        verify(fertilizerRepository).findByIdAndUserId(fertilizerId, userId);
        verify(fertilizerRepository, never()).delete(any());
        verify(fileStorageService, never()).deleteFile(anyString());
    }

    // ==================== UPDATE IMAGE TESTS ====================
    
    @Test
    void testUpdateImage_Success_WithOldImage() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath("old-image.jpg");
        
        when(fertilizerRepository.findById(fertilizerId)).thenReturn(Optional.of(testFertilizer));
        when(fertilizerRepository.save(any(Fertilizer.class))).thenReturn(testFertilizer);
        when(fileStorageService.deleteFile(anyString())).thenReturn(true);

        Fertilizer result = fertilizerService.updateImage(fertilizerId, "new-image.jpg");

        assertNotNull(result);
        verify(fertilizerRepository).findById(fertilizerId);
        verify(fileStorageService).deleteFile("old-image.jpg");
        verify(fertilizerRepository).save(any(Fertilizer.class));
    }

    @Test
    void testUpdateImage_Success_WithoutOldImage() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath(null);
        
        when(fertilizerRepository.findById(fertilizerId)).thenReturn(Optional.of(testFertilizer));
        when(fertilizerRepository.save(any(Fertilizer.class))).thenReturn(testFertilizer);

        Fertilizer result = fertilizerService.updateImage(fertilizerId, "new-image.jpg");

        assertNotNull(result);
        verify(fertilizerRepository).findById(fertilizerId);
        verify(fileStorageService, never()).deleteFile(anyString());
        verify(fertilizerRepository).save(any(Fertilizer.class));
    }

    @Test
    void testUpdateImage_Success_WithEmptyOldImagePath() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath("");
        
        when(fertilizerRepository.findById(fertilizerId)).thenReturn(Optional.of(testFertilizer));
        when(fertilizerRepository.save(any(Fertilizer.class))).thenReturn(testFertilizer);

        Fertilizer result = fertilizerService.updateImage(fertilizerId, "new-image.jpg");

        assertNotNull(result);
        verify(fileStorageService, never()).deleteFile(anyString());
        verify(fertilizerRepository).save(any(Fertilizer.class));
    }

    @Test
    void testUpdateImage_OldImageDeleteFails() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath("old-image.jpg");
        
        when(fertilizerRepository.findById(fertilizerId)).thenReturn(Optional.of(testFertilizer));
        doThrow(new RuntimeException("Delete failed"))
                .when(fileStorageService).deleteFile(anyString());
        when(fertilizerRepository.save(any(Fertilizer.class))).thenReturn(testFertilizer);

        Fertilizer result = fertilizerService.updateImage(fertilizerId, "new-image.jpg");

        assertNotNull(result);
        verify(fileStorageService).deleteFile("old-image.jpg");
        verify(fertilizerRepository).save(any(Fertilizer.class));
    }

    @Test
    void testUpdateImage_FertilizerNotFound() {
        UUID fertilizerId = UUID.randomUUID();
        when(fertilizerRepository.findById(fertilizerId)).thenReturn(Optional.empty());

        Fertilizer result = fertilizerService.updateImage(fertilizerId, "new-image.jpg");

        assertNull(result);
        verify(fertilizerRepository).findById(fertilizerId);
        verify(fileStorageService, never()).deleteFile(anyString());
        verify(fertilizerRepository, never()).save(any());
    }

    // ==================== GET FERTILIZERS BY TYPE TESTS ====================
    
    @Test
    void testGetFertilizersByType() {
        List<Fertilizer> fertilizers = Arrays.asList(testFertilizer);
        when(fertilizerRepository.searchFertilizers(userId, "Organik")).thenReturn(fertilizers);

        List<Fertilizer> result = fertilizerService.getFertilizersByType(userId, "Organik");

        assertEquals(1, result.size());
        verify(fertilizerRepository).searchFertilizers(userId, "Organik");
    }

    @Test
    void testGetFertilizersByType_EmptyResult() {
        when(fertilizerRepository.searchFertilizers(userId, "NonExistent"))
                .thenReturn(Collections.emptyList());

        List<Fertilizer> result = fertilizerService.getFertilizersByType(userId, "NonExistent");

        assertEquals(0, result.size());
        verify(fertilizerRepository).searchFertilizers(userId, "NonExistent");
    }

    // ==================== GET LOW STOCK FERTILIZERS TESTS ====================
    
    @Test
    void testGetLowStockFertilizers() {
        List<Fertilizer> lowStockFertilizers = Arrays.asList(testFertilizer);
        when(fertilizerRepository.findLowStockFertilizers(userId)).thenReturn(lowStockFertilizers);

        List<Fertilizer> result = fertilizerService.getLowStockFertilizers(userId);

        assertEquals(1, result.size());
        verify(fertilizerRepository).findLowStockFertilizers(userId);
    }

    @Test
    void testGetLowStockFertilizers_EmptyResult() {
        when(fertilizerRepository.findLowStockFertilizers(userId))
                .thenReturn(Collections.emptyList());

        List<Fertilizer> result = fertilizerService.getLowStockFertilizers(userId);

        assertEquals(0, result.size());
        verify(fertilizerRepository).findLowStockFertilizers(userId);
    }

    // ==================== GET EXPIRING SOON FERTILIZERS TESTS ====================
    
    @Test
    void testGetExpiringSoonFertilizers() {
        List<Fertilizer> expiringSoon = Arrays.asList(testFertilizer);
        when(fertilizerRepository.findExpiringSoonFertilizers(eq(userId), any(LocalDate.class)))
                .thenReturn(expiringSoon);

        List<Fertilizer> result = fertilizerService.getExpiringSoonFertilizers(userId);

        assertEquals(1, result.size());
        verify(fertilizerRepository).findExpiringSoonFertilizers(eq(userId), any(LocalDate.class));
    }

    @Test
    void testGetExpiringSoonFertilizers_EmptyResult() {
        when(fertilizerRepository.findExpiringSoonFertilizers(eq(userId), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        List<Fertilizer> result = fertilizerService.getExpiringSoonFertilizers(userId);

        assertEquals(0, result.size());
        verify(fertilizerRepository).findExpiringSoonFertilizers(eq(userId), any(LocalDate.class));
    }

    @Test
    void testGetExpiringSoonFertilizers_CorrectDateCalculation() {
        List<Fertilizer> expiringSoon = Arrays.asList(testFertilizer);
        LocalDate expectedDate = LocalDate.now().plusDays(30);
        
        when(fertilizerRepository.findExpiringSoonFertilizers(userId, expectedDate))
                .thenReturn(expiringSoon);

        List<Fertilizer> result = fertilizerService.getExpiringSoonFertilizers(userId);

        assertEquals(1, result.size());
        verify(fertilizerRepository).findExpiringSoonFertilizers(eq(userId), eq(expectedDate));
    }

    // ==================== GET TOTAL STOCK VALUE TESTS ====================
    
    @Test
    void testGetTotalStockValue_WithValue() {
        when(fertilizerRepository.getTotalStockValue(userId)).thenReturn(5000000.0);

        Double result = fertilizerService.getTotalStockValue(userId);

        assertEquals(5000000.0, result);
        verify(fertilizerRepository).getTotalStockValue(userId);
    }

    @Test
    void testGetTotalStockValue_Null() {
        when(fertilizerRepository.getTotalStockValue(userId)).thenReturn(null);

        Double result = fertilizerService.getTotalStockValue(userId);

        assertEquals(0.0, result);
        verify(fertilizerRepository).getTotalStockValue(userId);
    }

    @Test
    void testGetTotalStockValue_Zero() {
        when(fertilizerRepository.getTotalStockValue(userId)).thenReturn(0.0);

        Double result = fertilizerService.getTotalStockValue(userId);

        assertEquals(0.0, result);
        verify(fertilizerRepository).getTotalStockValue(userId);
    }

    // ==================== GET TOTAL STOCK TESTS ====================
    
    @Test
    void testGetTotalStock_WithValue() {
        when(fertilizerRepository.getTotalStock(userId)).thenReturn(1000L);

        Long result = fertilizerService.getTotalStock(userId);

        assertEquals(1000L, result);
        verify(fertilizerRepository).getTotalStock(userId);
    }

    @Test
    void testGetTotalStock_Null() {
        when(fertilizerRepository.getTotalStock(userId)).thenReturn(null);

        Long result = fertilizerService.getTotalStock(userId);

        assertEquals(0L, result);
        verify(fertilizerRepository).getTotalStock(userId);
    }

    @Test
    void testGetTotalStock_Zero() {
        when(fertilizerRepository.getTotalStock(userId)).thenReturn(0L);

        Long result = fertilizerService.getTotalStock(userId);

        assertEquals(0L, result);
        verify(fertilizerRepository).getTotalStock(userId);
    }

    // ==================== ADDITIONAL EDGE CASE TESTS ====================
    
    @Test
    void testDeleteFertilizer_WithWhitespaceImagePath() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath("   ");
        
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.of(testFertilizer));
        when(fileStorageService.deleteFile(anyString())).thenReturn(true);
        doNothing().when(fertilizerRepository).delete(any(Fertilizer.class));

        boolean result = fertilizerService.deleteFertilizer(userId, fertilizerId);

        assertTrue(result);
        verify(fertilizerRepository).delete(testFertilizer);
        verify(fileStorageService).deleteFile("   ");
    }

    @Test
    void testUpdateImage_WithWhitespaceOldImagePath() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath("   ");
        
        when(fertilizerRepository.findById(fertilizerId)).thenReturn(Optional.of(testFertilizer));
        when(fileStorageService.deleteFile(anyString())).thenReturn(true);
        when(fertilizerRepository.save(any(Fertilizer.class))).thenReturn(testFertilizer);

        Fertilizer result = fertilizerService.updateImage(fertilizerId, "new-image.jpg");

        assertNotNull(result);
        verify(fileStorageService).deleteFile("   ");
        verify(fertilizerRepository).save(any(Fertilizer.class));
    }
}