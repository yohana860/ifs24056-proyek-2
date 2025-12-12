package org.delcom.app.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LoginFormTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        // Setup validator untuk mengetes anotasi @NotBlank dan @Email
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // ========================================================================
    // 1. TEST POJO STANDARD (Constructor, Getter, Setter)
    // Bagian ini yang akan membuat coverage JaCoCo menjadi 100% Hijau
    // ========================================================================

    @Test
    @DisplayName("Test Constructor Kosong dan Setters")
    void testNoArgsConstructorAndSetters() {
        LoginForm loginForm = new LoginForm();
        
        loginForm.setUsername("user@test.com");
        loginForm.setPassword("password123");
        loginForm.setRememberMe(true);

        assertEquals("user@test.com", loginForm.getUsername());
        assertEquals("password123", loginForm.getPassword());
        assertTrue(loginForm.isRememberMe());
    }

    @Test
    @DisplayName("Test Constructor Parameter")
    void testAllArgsConstructor() {
        LoginForm loginForm = new LoginForm("admin@test.com", "adminPass");

        assertEquals("admin@test.com", loginForm.getUsername());
        assertEquals("adminPass", loginForm.getPassword());
        // Default boolean adalah false
        assertFalse(loginForm.isRememberMe());
    }

    // ========================================================================
    // 2. TEST VALIDASI ANOTASI (Logika Bisnis)
    // Bagian ini memastikan @Email dan @NotBlank berfungsi semestinya
    // ========================================================================

    @Test
    @DisplayName("Validasi: Sukses jika input valid")
    void testValidation_Success() {
        LoginForm loginForm = new LoginForm("valid@email.com", "pass123");
        
        Set<ConstraintViolation<LoginForm>> violations = validator.validate(loginForm);
        
        assertTrue(violations.isEmpty(), "Harusnya tidak ada error validasi");
    }

    @Test
    @DisplayName("Validasi: Error jika Username kosong/blank")
    void testValidation_BlankUsername() {
        LoginForm loginForm = new LoginForm("", "pass123"); // Username kosong
        
        Set<ConstraintViolation<LoginForm>> violations = validator.validate(loginForm);
        
        assertFalse(violations.isEmpty());
        // Pastikan pesan error sesuai dengan message di DTO
        boolean hasError = violations.stream()
                .anyMatch(v -> v.getMessage().equals("Email tidak boleh kosong"));
        assertTrue(hasError, "Harus ada pesan 'Email tidak boleh kosong'");
    }

    @Test
    @DisplayName("Validasi: Error jika Format Email salah")
    void testValidation_InvalidEmailFormat() {
        LoginForm loginForm = new LoginForm("bukan-email", "pass123");
        
        Set<ConstraintViolation<LoginForm>> violations = validator.validate(loginForm);
        
        assertFalse(violations.isEmpty());
        boolean hasError = violations.stream()
                .anyMatch(v -> v.getMessage().equals("Format email tidak valid"));
        assertTrue(hasError, "Harus ada pesan 'Format email tidak valid'");
    }

    @Test
    @DisplayName("Validasi: Error jika Password kosong")
    void testValidation_BlankPassword() {
        LoginForm loginForm = new LoginForm("user@email.com", ""); // Password kosong
        
        Set<ConstraintViolation<LoginForm>> violations = validator.validate(loginForm);
        
        assertFalse(violations.isEmpty());
        boolean hasError = violations.stream()
                .anyMatch(v -> v.getMessage().equals("Password tidak boleh kosong"));
        assertTrue(hasError, "Harus ada pesan 'Password tidak boleh kosong'");
    }
}