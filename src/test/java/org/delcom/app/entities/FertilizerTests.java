package org.delcom.app.entities;

import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
            
            assert (fertilizer.getUserId().equals(userId));
            assert (fertilizer.getName().equals("Pupuk Urea"));
            assert (fertilizer.getType().equals("Anorganik"));
            assert (fertilizer.getStock().equals(100));
            assert (fertilizer.getPrice().equals(50000.0));
            assert (fertilizer.getSupplier().equals("PT Pupuk Indonesia"));
            assert (fertilizer.getExpiryDate().equals(LocalDate.of(2025, 12, 31)));
            assert (fertilizer.getDescription().equals("Pupuk nitrogen untuk tanaman padi"));
            assert (fertilizer.getMinimumStock().equals(10)); // Default value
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
            
            assert (fertilizer.getUserId().equals(userId));
            assert (fertilizer.getName().equals("Pupuk NPK"));
            assert (fertilizer.getType().equals("Organik"));
            assert (fertilizer.getStock().equals(5));
            assert (fertilizer.getPrice().equals(75000.0));
            assert (fertilizer.getSupplier().equals("CV Tani Makmur"));
            assert (fertilizer.getExpiryDate().equals(LocalDate.of(2026, 6, 30)));
            assert (fertilizer.getDescription().equals("Pupuk lengkap untuk semua jenis tanaman"));
            assert (fertilizer.isLowStock() == true); // Stok 5 < minimumStock 10
        }
        
        // Fertilizer dengan nilai default
        {
            Fertilizer fertilizer = new Fertilizer();
            
            assert (fertilizer.getId() == null);
            assert (fertilizer.getUserId() == null);
            assert (fertilizer.getName() == null);
            assert (fertilizer.getType() == null);
            assert (fertilizer.getStock() == null);
            assert (fertilizer.getPrice() == null);
            assert (fertilizer.getSupplier() == null);
            assert (fertilizer.getExpiryDate() == null);
            assert (fertilizer.getDescription() == null);
            assert (fertilizer.getImagePath() == null);
            assert (fertilizer.getMinimumStock().equals(10)); // Default value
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
            
            assert (fertilizer.getId().equals(generatedId));
            assert (fertilizer.getUserId().equals(userId));
            assert (fertilizer.getName().equals("Pupuk Kompos"));
            assert (fertilizer.getType().equals("Organik"));
            assert (fertilizer.getStock().equals(50));
            assert (fertilizer.getPrice().equals(35000.0));
            assert (fertilizer.getSupplier().equals("Koperasi Tani"));
            assert (fertilizer.getExpiryDate().equals(LocalDate.of(2026, 3, 15)));
            assert (fertilizer.getDescription().equals("Pupuk organik dari bahan alami"));
            assert (fertilizer.getImagePath().equals("/images/kompos.jpg"));
            assert (fertilizer.getMinimumStock().equals(20));
            assert (fertilizer.getImageUrl().equals("/fertilizers/image//images/kompos.jpg"));
        }
    }
    
    @Test
    @DisplayName("Test helper methods untuk status stok")
    void testHelperMethodsStok() throws Exception {
        UUID userId = UUID.randomUUID();
        
        // Test isLowStock()
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk A", "Type A", 8, 10000.0,
                "Supplier A", LocalDate.now().plusDays(60), "Description A"
            );
            fertilizer.setMinimumStock(10);
            assert (fertilizer.isLowStock() == true); // 8 < 10
        }
        
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk B", "Type B", 15, 10000.0,
                "Supplier B", LocalDate.now().plusDays(60), "Description B"
            );
            fertilizer.setMinimumStock(10);
            assert (fertilizer.isLowStock() == false); // 15 >= 10
        }
    }
    
    @Test
    @DisplayName("Test helper methods untuk status kadaluarsa")
    void testHelperMethodsKadaluarsa() throws Exception {
        UUID userId = UUID.randomUUID();
        
        // Test isExpired()
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Expired", "Type A", 50, 10000.0,
                "Supplier A", LocalDate.now().minusDays(1), "Already expired"
            );
            assert (fertilizer.isExpired() == true);
        }
        
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Fresh", "Type B", 50, 10000.0,
                "Supplier B", LocalDate.now().plusDays(100), "Still fresh"
            );
            assert (fertilizer.isExpired() == false);
        }
        
        // Test isExpiringSoon()
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Soon", "Type C", 50, 10000.0,
                "Supplier C", LocalDate.now().plusDays(20), "Expiring soon"
            );
            assert (fertilizer.isExpiringSoon() == true); // 20 days < 30 days
        }
        
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Later", "Type D", 50, 10000.0,
                "Supplier D", LocalDate.now().plusDays(60), "Expiring later"
            );
            assert (fertilizer.isExpiringSoon() == false); // 60 days > 30 days
        }
        
        // Test edge case: exactly 30 days
        {
            Fertilizer fertilizer = new Fertilizer(
                userId, "Pupuk Exact", "Type E", 50, 10000.0,
                "Supplier E", LocalDate.now().plusDays(30), "Exactly 30 days"
            );
            assert (fertilizer.isExpiringSoon() == true); // Equal to 30 days
        }
    }
    
    @Test
    @DisplayName("Test getImageUrl dengan berbagai kondisi")
    void testGetImageUrl() throws Exception {
        // Image path ada
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setImagePath("pupuk123.jpg");
            assert (fertilizer.getImageUrl().equals("/fertilizers/image/pupuk123.jpg"));
        }
        
        // Image path null
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setImagePath(null);
            assert (fertilizer.getImageUrl() == null);
        }
        
        // Image path empty
        {
            Fertilizer fertilizer = new Fertilizer();
            fertilizer.setImagePath("");
            assert (fertilizer.getImageUrl() == null);
        }
    }
}