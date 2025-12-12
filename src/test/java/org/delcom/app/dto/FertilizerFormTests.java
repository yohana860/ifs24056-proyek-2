package org.delcom.app.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FertilizerFormTest {

    private Validator validator;
    private FertilizerForm form;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        form = new FertilizerForm();
    }

    // ==================== Constructor Tests ====================
    @Test
    void testDefaultConstructor() {
        FertilizerForm newForm = new FertilizerForm();
        assertNotNull(newForm);
        assertNull(newForm.getId());
        assertNull(newForm.getName());
    }

    // ==================== Getter and Setter Tests ====================
    @Test
    void testSetAndGetId() {
        UUID id = UUID.randomUUID();
        form.setId(id);
        assertEquals(id, form.getId());
    }

    @Test
    void testSetAndGetName() {
        form.setName("Pupuk Urea");
        assertEquals("Pupuk Urea", form.getName());
    }

    @Test
    void testSetAndGetType() {
        form.setType("Organik");
        assertEquals("Organik", form.getType());
    }

    @Test
    void testSetAndGetStock() {
        form.setStock(100);
        assertEquals(100, form.getStock());
    }

    @Test
    void testSetAndGetPrice() {
        form.setPrice(50000.50);
        assertEquals(50000.50, form.getPrice());
    }

    @Test
    void testSetAndGetSupplier() {
        form.setSupplier("PT Pupuk Indonesia");
        assertEquals("PT Pupuk Indonesia", form.getSupplier());
    }

    @Test
    void testSetAndGetExpiryDate() {
        LocalDate date = LocalDate.of(2025, 12, 31);
        form.setExpiryDate(date);
        assertEquals(date, form.getExpiryDate());
    }

    @Test
    void testSetAndGetDescription() {
        form.setDescription("Pupuk berkualitas tinggi");
        assertEquals("Pupuk berkualitas tinggi", form.getDescription());
    }

    @Test
    void testSetAndGetConfirmName() {
        form.setConfirmName("Pupuk Urea");
        assertEquals("Pupuk Urea", form.getConfirmName());
    }

    // ==================== Validation Tests - Valid Cases ====================
    @Test
    void testValidFertilizerForm() {
        form.setName("Pupuk NPK");
        form.setType("Anorganik");
        form.setStock(50);
        form.setPrice(75000.00);
        form.setSupplier("PT Petrokimia");
        form.setExpiryDate(LocalDate.now().plusYears(1));
        form.setDescription("Pupuk lengkap untuk tanaman");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertTrue(violations.isEmpty(), "Valid form should have no violations");
    }

    // ==================== Name Validation Tests ====================
    @Test
    void testNameNotBlank() {
        form.setName("");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Nama pupuk tidak boleh kosong")));
    }

    @Test
    void testNameNull() {
        form.setName(null);
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Nama pupuk tidak boleh kosong")));
    }

    @Test
    void testNameMaxLength() {
        String longName = "A".repeat(101);
        form.setName(longName);
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Nama pupuk maksimal 100 karakter")));
    }

    @Test
    void testNameExactly100Characters() {
        String exactName = "A".repeat(100);
        form.setName(exactName);
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    // ==================== Type Validation Tests ====================
    @Test
    void testTypeNotBlank() {
        form.setName("Pupuk A");
        form.setType("");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Tipe pupuk tidak boleh kosong")));
    }

    @Test
    void testTypeMaxLength() {
        String longType = "B".repeat(51);
        form.setName("Pupuk A");
        form.setType(longType);
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Tipe pupuk maksimal 50 karakter")));
    }

    // ==================== Stock Validation Tests ====================
    @Test
    void testStockNull() {
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(null);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Stok tidak boleh kosong")));
    }

    @Test
    void testStockNegative() {
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(-1);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Stok tidak boleh negatif")));
    }

    @Test
    void testStockZero() {
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(0);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("stock")));
    }

    // ==================== Price Validation Tests ====================
    @Test
    void testPriceNull() {
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(null);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Harga tidak boleh kosong")));
    }

    @Test
    void testPriceZero() {
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(0.0);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Harga harus lebih dari 0")));
    }

    @Test
    void testPriceMinimumValid() {
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(0.01);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("price")));
    }

    // ==================== Supplier Validation Tests ====================
    @Test
    void testSupplierNotBlank() {
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Supplier tidak boleh kosong")));
    }

    @Test
    void testSupplierMaxLength() {
        String longSupplier = "S".repeat(101);
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier(longSupplier);
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Supplier maksimal 100 karakter")));
    }

    // ==================== ExpiryDate Validation Tests ====================
    @Test
    void testExpiryDateNull() {
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(null);
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Tanggal kadaluarsa tidak boleh kosong")));
    }

    @Test
    void testExpiryDateValid() {
        LocalDate futureDate = LocalDate.now().plusMonths(6);
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(futureDate);
        form.setDescription("Description");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("expiryDate")));
    }

    // ==================== Description Validation Tests ====================
    @Test
    void testDescriptionNotBlank() {
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Deskripsi tidak boleh kosong")));
    }

    @Test
    void testDescriptionNull() {
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription(null);

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Deskripsi tidak boleh kosong")));
    }

    // ==================== ToString Test ====================
    @Test
    void testToString() {
        UUID id = UUID.randomUUID();
        form.setId(id);
        form.setName("Pupuk Kompos");
        form.setType("Organik");
        form.setStock(25);
        form.setPrice(45000.00);
        form.setSupplier("Toko Tani");
        form.setExpiryDate(LocalDate.of(2025, 6, 30));

        String toString = form.toString();
        
        assertNotNull(toString);
        assertTrue(toString.contains("FertilizerForm{"));
        assertTrue(toString.contains("id=" + id));
        assertTrue(toString.contains("name='Pupuk Kompos'"));
        assertTrue(toString.contains("type='Organik'"));
        assertTrue(toString.contains("stock=25"));
        assertTrue(toString.contains("price=45000.0"));
        assertTrue(toString.contains("supplier='Toko Tani'"));
        assertTrue(toString.contains("expiryDate=2025-06-30"));
    }

    // ==================== Multiple Violations Test ====================
    @Test
    void testMultipleValidationErrors() {
        form.setName("");
        form.setType("");
        form.setStock(null);
        form.setPrice(null);
        form.setSupplier("");
        form.setExpiryDate(null);
        form.setDescription("");

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        
        assertTrue(violations.size() >= 7, "Should have at least 7 validation errors");
    }

    // ==================== ConfirmName Tests ====================
    @Test
    void testConfirmNameNoValidation() {
        // confirmName tidak memiliki validasi, jadi bisa null atau empty
        form.setName("Pupuk A");
        form.setType("Organik");
        form.setStock(10);
        form.setPrice(50000.00);
        form.setSupplier("Supplier");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setDescription("Description");
        form.setConfirmName(null);

        Set<ConstraintViolation<FertilizerForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("confirmName")));
    }
}