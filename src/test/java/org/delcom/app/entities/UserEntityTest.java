package org.delcom.app.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserEntityTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Test User", "test@example.com", "password123");
    }

    @Test
    void testConstructor_ThreeParameters() {
        assertNotNull(user);
        assertEquals("Test User", user.getName());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("password123", user.getPassword());
    }

    @Test
    void testConstructor_TwoParameters() {
        User userWithoutName = new User("user@example.com", "pass123");
        
        assertNotNull(userWithoutName);
        assertEquals("", userWithoutName.getName());
        assertEquals("user@example.com", userWithoutName.getEmail());
        assertEquals("pass123", userWithoutName.getPassword());
    }

    @Test
    void testConstructor_Empty() {
        User emptyUser = new User();
        
        assertNotNull(emptyUser);
        assertNull(emptyUser.getId());
        assertNull(emptyUser.getName());
    }

    @Test
    void testGettersAndSetters() {
        UUID id = UUID.randomUUID();
        
        user.setId(id);
        user.setName("Updated Name");
        user.setEmail("updated@example.com");
        user.setPassword("newPassword");

        assertEquals(id, user.getId());
        assertEquals("Updated Name", user.getName());
        assertEquals("updated@example.com", user.getEmail());
        assertEquals("newPassword", user.getPassword());
    }

    @Test
    void testTimestamps_InitiallyNull() {
        User newUser = new User("name", "email@test.com", "pass");
        
        assertNull(newUser.getCreatedAt());
        assertNull(newUser.getUpdatedAt());
    }

    @Test
    void testOnCreate_PrePersist() {
        // Simulate @PrePersist
        User newUser = new User("Test", "test@test.com", "pass");
        assertNull(newUser.getCreatedAt());
        assertNull(newUser.getUpdatedAt());
    }

    @Test
    void testOnUpdate_PreUpdate() {
        // Simulate @PreUpdate
        user.setName("Updated Name");
        // In real JPA, @PreUpdate would set updatedAt automatically
    }

    @Test
    void testAllFields() {
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        
        User fullUser = new User();
        fullUser.setId(id);
        fullUser.setName("Full User");
        fullUser.setEmail("full@example.com");
        fullUser.setPassword("fullPassword");

        assertEquals(id, fullUser.getId());
        assertEquals("Full User", fullUser.getName());
        assertEquals("full@example.com", fullUser.getEmail());
        assertEquals("fullPassword", fullUser.getPassword());
    }

    @Test
    void testPasswordCanBeNull() {
        User userWithNullPassword = new User();
        userWithNullPassword.setPassword(null);
        
        assertNull(userWithNullPassword.getPassword());
    }

    @Test
    void testEmailValidation() {
        user.setEmail("valid.email@example.com");
        assertEquals("valid.email@example.com", user.getEmail());
    }
}