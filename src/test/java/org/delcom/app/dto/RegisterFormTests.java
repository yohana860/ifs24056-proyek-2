package org.delcom.app.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RegisterFormTest {

    private Validator validator;
    private RegisterForm form;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        form = new RegisterForm();
    }

    // ==================== Constructor Tests ====================
    @Test
    void testDefaultConstructor() {
        RegisterForm newForm = new RegisterForm();
        assertNotNull(newForm);
        assertNull(newForm.getName());
        assertNull(newForm.getEmail());
        assertNull(newForm.getPassword());
        assertNull(newForm.getConfirmPassword());
    }

    @Test
    void testParameterizedConstructor() {
        RegisterForm newForm = new RegisterForm("John Doe", "john@example.com", "password123", "password123");
        
        assertNotNull(newForm);
        assertEquals("John Doe", newForm.getName());
        assertEquals("john@example.com", newForm.getEmail());
        assertEquals("password123", newForm.getPassword());
        assertEquals("password123", newForm.getConfirmPassword());
    }

    // ==================== Getter and Setter Tests ====================
    @Test
    void testSetAndGetName() {
        form.setName("Alice Smith");
        assertEquals("Alice Smith", form.getName());
    }

    @Test
    void testSetAndGetEmail() {
        form.setEmail("alice@example.com");
        assertEquals("alice@example.com", form.getEmail());
    }

    @Test
    void testSetAndGetPassword() {
        form.setPassword("securePass123");
        assertEquals("securePass123", form.getPassword());
    }

    @Test
    void testSetAndGetConfirmPassword() {
        form.setConfirmPassword("securePass123");
        assertEquals("securePass123", form.getConfirmPassword());
    }

    // ==================== Validation Tests - Valid Case ====================
    @Test
    void testValidRegisterForm() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertTrue(violations.isEmpty(), "Valid form should have no violations");
    }

    // ==================== Name Validation Tests ====================
    @Test
    void testNameNotBlank() {
        form.setName("");
        form.setEmail("test@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Nama tidak boleh kosong")));
    }

    @Test
    void testNameNull() {
        form.setName(null);
        form.setEmail("test@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Nama tidak boleh kosong")));
    }

    @Test
    void testNameTooShort() {
        form.setName("AB");
        form.setEmail("test@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Nama harus antara 3-100 karakter")));
    }

    @Test
    void testNameMinimumValid() {
        form.setName("ABC");
        form.setEmail("test@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    void testNameTooLong() {
        String longName = "A".repeat(101);
        form.setName(longName);
        form.setEmail("test@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Nama harus antara 3-100 karakter")));
    }

    @Test
    void testNameMaximumValid() {
        String maxName = "A".repeat(100);
        form.setName(maxName);
        form.setEmail("test@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    void testNameWithWhitespace() {
        form.setName("   ");
        form.setEmail("test@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Nama tidak boleh kosong")));
    }

    // ==================== Email Validation Tests ====================
    @Test
    void testEmailNotBlank() {
        form.setName("John Doe");
        form.setEmail("");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Email tidak boleh kosong")));
    }

    @Test
    void testEmailNull() {
        form.setName("John Doe");
        form.setEmail(null);
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Email tidak boleh kosong")));
    }

    @Test
    void testEmailInvalidFormat() {
        form.setName("John Doe");
        form.setEmail("invalid-email");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Format email tidak valid")));
    }

    @Test
    void testEmailInvalidFormatNoAtSign() {
        form.setName("John Doe");
        form.setEmail("invalidemail.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Format email tidak valid")));
    }

    @Test
    void testEmailInvalidFormatNoDomain() {
        form.setName("John Doe");
        form.setEmail("invalid@");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Format email tidak valid")));
    }

    @Test
    void testEmailValidFormat() {
        String[] validEmails = {
            "user@example.com",
            "user.name@example.com",
            "user+tag@example.co.id",
            "user123@test-domain.com"
        };

        for (String email : validEmails) {
            RegisterForm testForm = new RegisterForm("John Doe", email, "password123", "password123");
            Set<ConstraintViolation<RegisterForm>> violations = validator.validate(testForm);
            assertTrue(violations.stream()
                    .noneMatch(v -> v.getPropertyPath().toString().equals("email")),
                    "Email " + email + " should be valid");
        }
    }

    // ==================== Password Validation Tests ====================
    @Test
    void testPasswordNotBlank() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Password tidak boleh kosong")));
    }

    @Test
    void testPasswordNull() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword(null);
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Password tidak boleh kosong")));
    }

    @Test
    void testPasswordTooShort() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("12345");
        form.setConfirmPassword("12345");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Password minimal 6 karakter")));
    }

    @Test
    void testPasswordMinimumValid() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("123456");
        form.setConfirmPassword("123456");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void testPasswordWithWhitespace() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("      ");
        form.setConfirmPassword("123456");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Password tidak boleh kosong")));
    }

    // ==================== ConfirmPassword Validation Tests ====================
    @Test
    void testConfirmPasswordNotBlank() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Konfirmasi password tidak boleh kosong")));
    }

    @Test
    void testConfirmPasswordNull() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("password123");
        form.setConfirmPassword(null);

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Konfirmasi password tidak boleh kosong")));
    }

    @Test
    void testConfirmPasswordWithWhitespace() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("   ");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Konfirmasi password tidak boleh kosong")));
    }

    @Test
    void testPasswordAndConfirmPasswordMatch() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertTrue(violations.isEmpty());
    }

    @Test
    void testPasswordAndConfirmPasswordMismatch() {
        // Note: Bean Validation tidak mengecek kesamaan antara dua field
        // Ini biasanya dihandle di controller/service layer
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("differentPassword");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        // Validation akan pass karena tidak ada constraint untuk matching
        assertTrue(violations.isEmpty());
        
        // Tapi kita bisa assert bahwa password tidak sama
        assertNotEquals(form.getPassword(), form.getConfirmPassword());
    }

    // ==================== Multiple Violations Test ====================
    @Test
    void testMultipleValidationErrors() {
        form.setName("");
        form.setEmail("invalid-email");
        form.setPassword("123");
        form.setConfirmPassword("");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        
        assertTrue(violations.size() >= 4, "Should have at least 4 validation errors");
    }

    @Test
    void testAllFieldsNull() {
        form.setName(null);
        form.setEmail(null);
        form.setPassword(null);
        form.setConfirmPassword(null);

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        
        assertTrue(violations.size() >= 4, "Should have at least 4 validation errors");
    }

    // ==================== Edge Cases Tests ====================
    @Test
    void testSpecialCharactersInName() {
        form.setName("John O'Doe-Smith");
        form.setEmail("john@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    void testUnicodeCharactersInName() {
        form.setName("José García");
        form.setEmail("jose@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    void testLongPassword() {
        String longPassword = "a".repeat(200);
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword(longPassword);
        form.setConfirmPassword(longPassword);

        Set<ConstraintViolation<RegisterForm>> violations = validator.validate(form);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("password")),
                "Long password should be valid as there's no max length constraint");
    }

    // ==================== Business Logic Tests ====================
    @Test
    void testPasswordMatchingLogic() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        // Simulate business logic check
        boolean passwordsMatch = form.getPassword().equals(form.getConfirmPassword());
        assertTrue(passwordsMatch, "Passwords should match");
    }

    @Test
    void testPasswordNotMatchingLogic() {
        form.setName("John Doe");
        form.setEmail("john@example.com");
        form.setPassword("password123");
        form.setConfirmPassword("differentPassword");

        // Simulate business logic check
        boolean passwordsMatch = form.getPassword().equals(form.getConfirmPassword());
        assertFalse(passwordsMatch, "Passwords should not match");
    }
}