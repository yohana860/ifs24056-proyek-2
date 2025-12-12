package org.delcom.app.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FertilizerTests {
    
    @Test
    @DisplayName("Membuat instance dari kelas Fertilizer")
    void testMembuatInstanceFertilizer() throws Exception {
        UUID userId = UUID.randomUUID();
        
        // Fertilizer dengan data lengkap
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, 
                "Pupuk Urea", 
                "Anorganik", 
                100, 
                50000.0,
                "PT Pupuk Indonesia", 
                LocalDate.of(2025, 12, 31), 
                "Pupuk nitrogen untuk tanaman padi"
            );
            
            assertEquals(userId, fertilizer.getUserId());
            assertEquals("Pupuk Urea", fertilizer.getName());
            assertEquals("Anorganik", fertilizer.getType());
            assertEquals(100, fertilizer.getStock());
            assertEquals(50000.0, fertilizer.getPrice());
            assertEquals("PT Pupuk Indonesia", fertilizer.getSupplier());
            assertEquals(LocalDate.of(2025, 12, 31), fertilizer.getExpiryDate());
            assertEquals("Pupuk nitrogen untuk tanaman padi", fertilizer.getDescription());
            assertEquals(10, fertilizer.getMinimumStock());
        }
        
        // Fertilizer dengan stok rendah
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, 
                "Pupuk NPK", 
                "Organik", 
                5, 
                75000.0,
                "CV Tani Makmur", 
                LocalDate.of(2026, 6, 30), 
                "Pupuk lengkap untuk semua jenis tanaman"
            );
            
            assertEquals(userId, fertilizer.getUserId());
            assertEquals("Pupuk NPK", fertilizer.getName());
            assertEquals("Organik", fertilizer.getType());
            assertEquals(5, fertilizer.getStock());
            assertEquals(75000.0, fertilizer.getPrice());
            assertEquals("CV Tani Makmur", fertilizer.getSupplier());
            assertEquals(LocalDate.of(2026, 6, 30), fertilizer.getExpiryDate());
            assertEquals("Pupuk lengkap untuk semua jenis tanaman", fertilizer.getDescription());
            assertTrue(fertilizer.isLowStock());
        }
        
        // Fertilizer dengan nilai default
        {
            Fertilizer fertilizer = new Fertilizer();
            
            assertNull(fertilizer.getId());
            assertNull(fertilizer.getUserId());
            assertNull(fertilizer.getName());
            assertNull(fertilizer.getType());
            assertNull(fertilizer.getStock());
            assertNull(fertilizer.getPrice());
            assertNull(fertilizer.getSupplier());
            assertNull(fertilizer.getExpiryDate());
            assertNull(fertilizer.getDescription());
            assertNull(fertilizer.getImagePath());
            assertEquals(10, fertilizer.getMinimumStock());
        }
        
        // Fertilizer dengan setNilai
        {
            Fertilizer fertilizer = new Fertilizer();
            UUID generatedId = UUID.randomUUID();
            
            fertilizer.setId(generatedId);
            fertilizer.setUserId(userId);
            fertilizer.setName("Pupuk Kompos");
            fertilizer.setType("Organik");
            fertilizer.setStock(50);
            fertilizer.setPrice(35000.0);
            fertilizer.setSupplier("Koperasi Tani");
            fertilizer.setExpiryDate(LocalDate.of(2026, 3, 15));
            fertilizer.setDescription("Pupuk organik dari bahan alami");
            fertilizer.setImagePath("/images/kompos.jpg");
            fertilizer.setMinimumStock(20);
            
            assertEquals(generatedId, fertilizer.getId());
            assertEquals(userId, fertilizer.getUserId());
            assertEquals("Pupuk Kompos", fertilizer.getName());
            assertEquals("Organik", fertilizer.getType());
            assertEquals(50, fertilizer.getStock());
            assertEquals(35000.0, fertilizer.getPrice());
            assertEquals("Koperasi Tani", fertilizer.getSupplier());
            assertEquals(LocalDate.of(2026, 3, 15), fertilizer.getExpiryDate());
            assertEquals("Pupuk organik dari bahan alami", fertilizer.getDescription());
            assertEquals("/images/kompos.jpg", fertilizer.getImagePath());
            assertEquals(20, fertilizer.getMinimumStock());
            assertEquals("/fertilizers/image//images/kompos.jpg", fertilizer.getImageUrl());
        }
    }
    
    @Test
    @DisplayName("Test helper methods untuk status stok")
    void testHelperMethodsStok() throws Exception {
        UUID userId = UUID.randomUUID();
        
        // Test isLowStock() - stok rendah
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk A", "Type A", 8, 10000.0,
                "Supplier A", LocalDate.now().plusDays(60), "Description A"
            );
            fertilizer.setMinimumStock(10);
            assertTrue(fertilizer.isLowStock());
        }
        
        // Test isLowStock() - stok cukup
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk B", "Type B", 15, 10000.0,
                "Supplier B", LocalDate.now().plusDays(60), "Description B"
            );
            fertilizer.setMinimumStock(10);
            assertFalse(fertilizer.isLowStock());
        }
        
        // Test isLowStock() - stok sama dengan minimum
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk C", "Type C", 10, 10000.0,
                "Supplier C", LocalDate.now().plusDays(60), "Description C"
            );
            fertilizer.setMinimumStock(10);
            assertFalse(fertilizer.isLowStock());
        }
        
        // Test isLowStock() - stock null
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setMinimumStock(10);
            assertFalse(fertilizer.isLowStock());
        }
        
        // Test isLowStock() - minimumStock null
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setStock(5);
            fertilizer.setMinimumStock(null);
            assertFalse(fertilizer.isLowStock());
        }
        
        // Test isLowStock() - both null
        {
            Fertilizer fertilizer = new Fertilizer();
            assertFalse(fertilizer.isLowStock());
        }
    }
    
    @Test
    @DisplayName("Test helper methods untuk status kadaluarsa")
    void testHelperMethodsKadaluarsa() throws Exception {
        UUID userId = UUID.randomUUID();
        
        // Test isExpired() - sudah kadaluarsa
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Expired", "Type A", 50, 10000.0,
                "Supplier A", LocalDate.now().minusDays(1), "Already expired"
            );
            assertTrue(fertilizer.isExpired());
        }
        
        // Test isExpired() - belum kadaluarsa
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Fresh", "Type B", 50, 10000.0,
                "Supplier B", LocalDate.now().plusDays(100), "Still fresh"
            );
            assertFalse(fertilizer.isExpired());
        }
        
        // Test isExpired() - expiryDate null
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setExpiryDate(null);
            assertFalse(fertilizer.isExpired());
        }
        
        // Test isExpired() - hari ini (edge case)
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Today", "Type C", 50, 10000.0,
                "Supplier C", LocalDate.now(), "Expires today"
            );
            assertFalse(fertilizer.isExpired());
        }
        
        // Test isExpiringSoon() - akan kadaluarsa dalam 20 hari
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Soon", "Type D", 50, 10000.0,
                "Supplier D", LocalDate.now().plusDays(20), "Expiring soon"
            );
            assertTrue(fertilizer.isExpiringSoon());
        }
        
        // Test isExpiringSoon() - masih lama (60 hari)
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Later", "Type E", 50, 10000.0,
                "Supplier E", LocalDate.now().plusDays(60), "Expiring later"
            );
            assertFalse(fertilizer.isExpiringSoon());
        }
        
        // Test isExpiringSoon() - tepat 30 hari
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Exact", "Type F", 50, 10000.0,
                "Supplier F", LocalDate.now().plusDays(30), "Exactly 30 days"
            );
            assertTrue(fertilizer.isExpiringSoon());
        }
        
        // Test isExpiringSoon() - expiryDate null
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setExpiryDate(null);
            assertFalse(fertilizer.isExpiringSoon());
        }
        
        // Test isExpiringSoon() - sudah kadaluarsa (minus days)
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Expired Soon", "Type G", 50, 10000.0,
                "Supplier G", LocalDate.now().minusDays(5), "Already expired"
            );
            assertTrue(fertilizer.isExpiringSoon());
        }
        
        // Test isExpiringSoon() - 1 hari lagi
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Tomorrow", "Type H", 50, 10000.0,
                "Supplier H", LocalDate.now().plusDays(1), "Tomorrow"
            );
            assertTrue(fertilizer.isExpiringSoon());
        }
    }
    
    @Test
    @DisplayName("Test getImageUrl dengan berbagai kondisi")
    void testGetImageUrl() throws Exception {
        // Image path ada
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setImagePath("pupuk123.jpg");
            assertEquals("/fertilizers/image/pupuk123.jpg", fertilizer.getImageUrl());
        }
        
        // Image path null
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setImagePath(null);
            assertNull(fertilizer.getImageUrl());
        }
        
        // Image path empty
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setImagePath("");
            assertNull(fertilizer.getImageUrl());
        }
        
        // Image path dengan spasi
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setImagePath("   ");
            assertNotNull(fertilizer.getImageUrl());
            assertEquals("/fertilizers/image/   ", fertilizer.getImageUrl());
        }
        
        // Image path dengan path lengkap
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setImagePath("uploads/fertilizers/pupuk_organik.png");
            assertEquals("/fertilizers/image/uploads/fertilizers/pupuk_organik.png", fertilizer.getImageUrl());
        }
    }
    
    @Test
    @DisplayName("Test toString method")
    void testToString() {
        UUID userId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        
        Fertilizer fertilizer = new Fertilizer(
            userId, 
            "Pupuk Test", 
            "Type Test", 
            100, 
            50000.0,
            "Supplier Test", 
            LocalDate.of(2025, 12, 31), 
            "Description Test"
        );
        fertilizer.setId(id);
        fertilizer.setImagePath("test.jpg");
        
        String result = fertilizer.toString();
        
        assertTrue(result.contains("Fertilizer{"));
        assertTrue(result.contains("id=" + id));
        assertTrue(result.contains("userId=" + userId));
        assertTrue(result.contains("name='Pupuk Test'"));
        assertTrue(result.contains("type='Type Test'"));
        assertTrue(result.contains("stock=100"));
        assertTrue(result.contains("price=50000.0"));
        assertTrue(result.contains("supplier='Supplier Test'"));
        assertTrue(result.contains("imagePath='test.jpg'"));
    }
    
    @Test
    @DisplayName("Test setCreatedAt dan getCreatedAt")
    void testCreatedAtMethods() {
        Fertilizer fertilizer = new Fertilizer();
        LocalDateTime now = LocalDateTime.now();
        
        fertilizer.setCreatedAt(now);
        assertEquals(now, fertilizer.getCreatedAt());
        
        // Test dengan null
        fertilizer.setCreatedAt(null);
        assertNull(fertilizer.getCreatedAt());
    }
    
    @Test
    @DisplayName("Test setUpdatedAt dan getUpdatedAt")
    void testUpdatedAtMethods() {
        Fertilizer fertilizer = new Fertilizer();
        LocalDateTime now = LocalDateTime.now();
        
        fertilizer.setUpdatedAt(now);
        assertEquals(now, fertilizer.getUpdatedAt());
        
        // Test dengan null
        fertilizer.setUpdatedAt(null);
        assertNull(fertilizer.getUpdatedAt());
    }
    
    @Test
    @DisplayName("Test semua setter dan getter")
    void testAllSettersAndGetters() {
        Fertilizer fertilizer = new Fertilizer();
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        LocalDate expiryDate = LocalDate.of(2025, 12, 31);
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();
        
        // Set semua nilai
        fertilizer.setId(id);
        fertilizer.setUserId(userId);
        fertilizer.setName("Test Name");
        fertilizer.setType("Test Type");
        fertilizer.setStock(100);
        fertilizer.setPrice(50000.0);
        fertilizer.setSupplier("Test Supplier");
        fertilizer.setExpiryDate(expiryDate);
        fertilizer.setDescription("Test Description");
        fertilizer.setImagePath("test.jpg");
        fertilizer.setMinimumStock(15);
        fertilizer.setCreatedAt(createdAt);
        fertilizer.setUpdatedAt(updatedAt);
        
        // Verify semua nilai
        assertEquals(id, fertilizer.getId());
        assertEquals(userId, fertilizer.getUserId());
        assertEquals("Test Name", fertilizer.getName());
        assertEquals("Test Type", fertilizer.getType());
        assertEquals(100, fertilizer.getStock());
        assertEquals(50000.0, fertilizer.getPrice());
        assertEquals("Test Supplier", fertilizer.getSupplier());
        assertEquals(expiryDate, fertilizer.getExpiryDate());
        assertEquals("Test Description", fertilizer.getDescription());
        assertEquals("test.jpg", fertilizer.getImagePath());
        assertEquals(15, fertilizer.getMinimumStock());
        assertEquals(createdAt, fertilizer.getCreatedAt());
        assertEquals(updatedAt, fertilizer.getUpdatedAt());
    }
    
    @Test
    @DisplayName("Test edge cases untuk isLowStock")
    void testIsLowStockEdgeCases() {
        Fertilizer fertilizer = new Fertilizer();
        
        // Case 1: stock = 0, minimumStock = 10
        fertilizer.setStock(0);
        fertilizer.setMinimumStock(10);
        assertTrue(fertilizer.isLowStock());
        
        // Case 2: stock = 10, minimumStock = 10 (boundary)
        fertilizer.setStock(10);
        fertilizer.setMinimumStock(10);
        assertFalse(fertilizer.isLowStock());
        
        // Case 3: stock = 9, minimumStock = 10 (just below)
        fertilizer.setStock(9);
        fertilizer.setMinimumStock(10);
        assertTrue(fertilizer.isLowStock());
        
        // Case 4: stock = 11, minimumStock = 10 (just above)
        fertilizer.setStock(11);
        fertilizer.setMinimumStock(10);
        assertFalse(fertilizer.isLowStock());
        
        // Case 5: negative stock
        fertilizer.setStock(-5);
        fertilizer.setMinimumStock(10);
        assertTrue(fertilizer.isLowStock());
        
        // Case 6: minimumStock = 0
        fertilizer.setStock(5);
        fertilizer.setMinimumStock(0);
        assertFalse(fertilizer.isLowStock());
    }
    
    @Test
    @DisplayName("Test edge cases untuk expiry date methods")
    void testExpiryDateEdgeCases() {
        UUID userId = UUID.randomUUID();
        Fertilizer fertilizer;
        
        // Test untuk isExpiringSoon dengan berbagai rentang hari
        for (int days = 0; days <= 35; days++) {
            fertilizer = new Fertilizer(
                userId, "Test", "Type", 50, 10000.0,
                "Supplier", LocalDate.now().plusDays(days), "Desc"
            );
            
            if (days <= 30) {
                assertTrue(fertilizer.isExpiringSoon(), 
                    "Should be expiring soon for " + days + " days");
            } else {
                assertFalse(fertilizer.isExpiringSoon(), 
                    "Should NOT be expiring soon for " + days + " days");
            }
        }
        
        // Test untuk isExpired dengan hari ini
        fertilizer = new Fertilizer(
            userId, "Today", "Type", 50, 10000.0,
            "Supplier", LocalDate.now(), "Expires today"
        );
        assertFalse(fertilizer.isExpired());
        
        // Test untuk isExpired dengan kemarin
        fertilizer = new Fertilizer(
            userId, "Yesterday", "Type", 50, 10000.0,
            "Supplier", LocalDate.now().minusDays(1), "Expired yesterday"
        );
        assertTrue(fertilizer.isExpired());
    }
    
    @Test
    @DisplayName("Test constructor dengan semua parameter")
    void testConstructorWithAllParameters() {
        UUID userId = UUID.randomUUID();
        String name = "Pupuk Premium";
        String type = "Organik";
        Integer stock = 200;
        Double price = 75000.0;
        String supplier = "PT Pupuk Nusantara";
        LocalDate expiryDate = LocalDate.of(2026, 12, 31);
        String description = "Pupuk organik premium berkualitas tinggi";
        
        Fertilizer fertilizer = new Fertilizer(
            userId, name, type, stock, price, supplier, expiryDate, description
        );
        
        assertNotNull(fertilizer);
        assertEquals(userId, fertilizer.getUserId());
        assertEquals(name, fertilizer.getName());
        assertEquals(type, fertilizer.getType());
        assertEquals(stock, fertilizer.getStock());
        assertEquals(price, fertilizer.getPrice());
        assertEquals(supplier, fertilizer.getSupplier());
        assertEquals(expiryDate, fertilizer.getExpiryDate());
        assertEquals(description, fertilizer.getDescription());
        assertEquals(10, fertilizer.getMinimumStock()); // Default value
        assertNull(fertilizer.getId()); // Belum di-generate
        assertNull(fertilizer.getImagePath()); // Tidak di-set di constructor
        assertNull(fertilizer.getCreatedAt()); // Akan di-set oleh JPA
        assertNull(fertilizer.getUpdatedAt()); // Akan di-set oleh JPA
    }
    
    @Test
    @DisplayName("Test kombinasi berbagai kondisi")
    void testVariousCombinations() {
        UUID userId = UUID.randomUUID();
        
        // Pupuk dengan stok rendah DAN akan kadaluarsa
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Kritis", "Type", 3, 10000.0,
                "Supplier", LocalDate.now().plusDays(15), "Critical"
            );
            assertTrue(fertilizer.isLowStock());
            assertTrue(fertilizer.isExpiringSoon());
            assertFalse(fertilizer.isExpired());
        }
        
        // Pupuk dengan stok cukup TAPI sudah kadaluarsa
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Expired", "Type", 100, 10000.0,
                "Supplier", LocalDate.now().minusDays(10), "Expired but plenty"
            );
            assertFalse(fertilizer.isLowStock());
            assertTrue(fertilizer.isExpired());
            assertTrue(fertilizer.isExpiringSoon());
        }
        
        // Pupuk sempurna (stok cukup dan belum kadaluarsa)
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Perfect", "Type", 100, 10000.0,
                "Supplier", LocalDate.now().plusDays(100), "Perfect condition"
            );
            assertFalse(fertilizer.isLowStock());
            assertFalse(fertilizer.isExpired());
            assertFalse(fertilizer.isExpiringSoon());
        }
    }
}