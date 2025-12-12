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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
    void testGetAllFertilizers_WithoutSearch() {
        List<Fertilizer> fertilizers = Arrays.asList(testFertilizer);
        when(fertilizerRepository.findByUserId(userId)).thenReturn(fertilizers);

        List<Fertilizer> result = fertilizerService.getAllFertilizers(userId, null);

        assertEquals(1, result.size());
        verify(fertilizerRepository).findByUserId(userId);
        verify(fertilizerRepository, never()).searchFertilizers(any(), any());
    }

    @Test
    void testGetAllFertilizers_WithSearch() {
        List<Fertilizer> fertilizers = Arrays.asList(testFertilizer);
        when(fertilizerRepository.searchFertilizers(userId, "Urea")).thenReturn(fertilizers);

        List<Fertilizer> result = fertilizerService.getAllFertilizers(userId, "Urea");

        assertEquals(1, result.size());
        verify(fertilizerRepository).searchFertilizers(userId, "Urea");
        verify(fertilizerRepository, never()).findByUserId(any());
    }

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
        verify(fertilizerRepository, never()).save(any());
    }

    @Test
    void testDeleteFertilizer_Success() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath("test-image.jpg");
        
        when(fertilizerRepository.findByIdAndUserId(fertilizerId, userId))
                .thenReturn(Optional.of(testFertilizer));
        doNothing().when(fertilizerRepository).delete(any(Fertilizer.class));
        when(fileStorageService.deleteFile(anyString())).thenReturn(true);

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
        verify(fertilizerRepository, never()).delete(any());
    }

    @Test
    void testUpdateImage_Success() {
        UUID fertilizerId = testFertilizer.getId();
        testFertilizer.setImagePath("old-image.jpg");
        
        when(fertilizerRepository.findById(fertilizerId)).thenReturn(Optional.of(testFertilizer));
        when(fertilizerRepository.save(any(Fertilizer.class))).thenReturn(testFertilizer);
        when(fileStorageService.deleteFile(anyString())).thenReturn(true);

        Fertilizer result = fertilizerService.updateImage(fertilizerId, "new-image.jpg");

        assertNotNull(result);
        verify(fileStorageService).deleteFile("old-image.jpg");
        verify(fertilizerRepository).save(any(Fertilizer.class));
    }

    @Test
    void testGetLowStockFertilizers() {
        List<Fertilizer> lowStockFertilizers = Arrays.asList(testFertilizer);
        when(fertilizerRepository.findLowStockFertilizers(userId)).thenReturn(lowStockFertilizers);

        List<Fertilizer> result = fertilizerService.getLowStockFertilizers(userId);

        assertEquals(1, result.size());
        verify(fertilizerRepository).findLowStockFertilizers(userId);
    }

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
    void testGetTotalStockValue() {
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
    }

    @Test
    void testGetTotalStock() {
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
    }
}