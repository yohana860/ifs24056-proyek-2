package org.delcom.app.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FertilizerEntityTest {

    private Fertilizer fertilizer;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        fertilizer = new Fertilizer(
                userId,
                "Pupuk Urea",
                "Organik",
                100,
                50000.0,
                "PT Pertani",
                LocalDate.now().plusMonths(6),
                "Pupuk untuk tanaman padi"
        );
    }

    @Test
    void testConstructor_WithParameters() {
        assertNotNull(fertilizer);
        assertEquals(userId, fertilizer.getUserId());
        assertEquals("Pupuk Urea", fertilizer.getName());
        assertEquals("Organik", fertilizer.getType());
        assertEquals(100, fertilizer.getStock());
        assertEquals(50000.0, fertilizer.getPrice());
        assertEquals("PT Pertani", fertilizer.getSupplier());
        assertEquals("Pupuk untuk tanaman padi", fertilizer.getDescription());
        assertEquals(10, fertilizer.getMinimumStock()); // Default value
    }

    @Test
    void testConstructor_Empty() {
        Fertilizer emptyFertilizer = new Fertilizer();
        assertNotNull(emptyFertilizer);
        assertNull(emptyFertilizer.getId());
        assertNull(emptyFertilizer.getName());
    }

    @Test
    void testGettersAndSetters() {
        UUID id = UUID.randomUUID();
        fertilizer.setId(id);
        fertilizer.setName("Updated Name");
        fertilizer.setType("Kimia");
        fertilizer.setStock(200);
        fertilizer.setPrice(75000.0);
        fertilizer.setSupplier("PT Baru");
        fertilizer.setDescription("Updated description");
        fertilizer.setMinimumStock(20);

        assertEquals(id, fertilizer.getId());
        assertEquals("Updated Name", fertilizer.getName());
        assertEquals("Kimia", fertilizer.getType());
        assertEquals(200, fertilizer.getStock());
        assertEquals(75000.0, fertilizer.getPrice());
        assertEquals("PT Baru", fertilizer.getSupplier());
        assertEquals("Updated description", fertilizer.getDescription());
        assertEquals(20, fertilizer.getMinimumStock());
    }

    @Test
    void testImagePath() {
        assertNull(fertilizer.getImagePath());
        
        fertilizer.setImagePath("test-image.jpg");
        assertEquals("test-image.jpg", fertilizer.getImagePath());
    }

    @Test
    void testGetImageUrl_WithImagePath() {
        fertilizer.setImagePath("test-image.jpg");
        assertEquals("/fertilizers/image/test-image.jpg", fertilizer.getImageUrl());
    }

    @Test
    void testGetImageUrl_WithoutImagePath() {
        assertNull(fertilizer.getImageUrl());
    }

    @Test
    void testGetImageUrl_EmptyImagePath() {
        fertilizer.setImagePath("");
        assertNull(fertilizer.getImageUrl());
    }

    @Test
    void testIsLowStock_True() {
        fertilizer.setStock(5); // Less than minimum (10)
        assertTrue(fertilizer.isLowStock());
    }

    @Test
    void testIsLowStock_False() {
        fertilizer.setStock(15); // More than minimum (10)
        assertFalse(fertilizer.isLowStock());
    }

    @Test
    void testIsLowStock_Exact() {
        fertilizer.setStock(10); // Equal to minimum
        assertFalse(fertilizer.isLowStock()); // Should be false (not less than)
    }

    @Test
    void testIsLowStock_NullStock() {
        fertilizer.setStock(null);
        assertFalse(fertilizer.isLowStock());
    }

    @Test
    void testIsExpiringSoon_True() {
        fertilizer.setExpiryDate(LocalDate.now().plusDays(15)); // 15 days from now
        assertTrue(fertilizer.isExpiringSoon());
    }

    @Test
    void testIsExpiringSoon_False() {
        fertilizer.setExpiryDate(LocalDate.now().plusDays(60)); // 60 days from now
        assertFalse(fertilizer.isExpiringSoon());
    }

    @Test
    void testIsExpiringSoon_ExactlyThirtyDays() {
        fertilizer.setExpiryDate(LocalDate.now().plusDays(30)); // Exactly 30 days
        assertTrue(fertilizer.isExpiringSoon());
    }

    @Test
    void testIsExpiringSoon_NullExpiryDate() {
        fertilizer.setExpiryDate(null);
        assertFalse(fertilizer.isExpiringSoon());
    }

    @Test
    void testIsExpired_True() {
        fertilizer.setExpiryDate(LocalDate.now().minusDays(1)); // Yesterday
        assertTrue(fertilizer.isExpired());
    }

    @Test
    void testIsExpired_False() {
        fertilizer.setExpiryDate(LocalDate.now().plusDays(10)); // Future date
        assertFalse(fertilizer.isExpired());
    }

    @Test
    void testIsExpired_Today() {
        fertilizer.setExpiryDate(LocalDate.now()); // Today
        assertFalse(fertilizer.isExpired()); // Should be false (not before today)
    }

    @Test
    void testIsExpired_NullExpiryDate() {
        fertilizer.setExpiryDate(null);
        assertFalse(fertilizer.isExpired());
    }

    @Test
    void testToString() {
        String result = fertilizer.toString();
        
        assertNotNull(result);
        assertTrue(result.contains("Fertilizer{"));
        assertTrue(result.contains("name='Pupuk Urea'"));
        assertTrue(result.contains("type='Organik'"));
        assertTrue(result.contains("stock=100"));
        assertTrue(result.contains("price=50000.0"));
    }
}