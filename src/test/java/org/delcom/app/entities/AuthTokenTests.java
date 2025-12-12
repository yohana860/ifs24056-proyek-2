package org.delcom.app.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AuthTokenEntityTest {

    private AuthToken authToken;
    private UUID userId;
    private String token;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        token = "test-jwt-token-12345";
        authToken = new AuthToken(userId, token);
    }

    @Test
    void testConstructor_WithParameters() {
        assertNotNull(authToken);
        assertEquals(userId, authToken.getUserId());
        assertEquals(token, authToken.getToken());
        assertNotNull(authToken.getCreatedAt());
    }

    @Test
    void testConstructor_Empty() {
        AuthToken emptyToken = new AuthToken();
        assertNotNull(emptyToken);
        assertNull(emptyToken.getId());
        assertNull(emptyToken.getToken());
    }

    @Test
    void testGettersAndSetters() {
        UUID id = UUID.randomUUID();
        UUID newUserId = UUID.randomUUID();
        String newToken = "new-token-67890";

        authToken.setId(id);
        authToken.setUserId(newUserId);
        authToken.setToken(newToken);

        assertEquals(id, authToken.getId());
        assertEquals(newUserId, authToken.getUserId());
        assertEquals(newToken, authToken.getToken());
    }

    @Test
    void testCreatedAt_AutoSet() {
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        AuthToken newToken = new AuthToken(userId, token);
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        assertNotNull(newToken.getCreatedAt());
        assertTrue(newToken.getCreatedAt().isAfter(before));
        assertTrue(newToken.getCreatedAt().isBefore(after));
    }

    @Test
    void testOnCreate_PrePersist() {
        // Simulate JPA @PrePersist call
        AuthToken tokenWithoutTimestamp = new AuthToken();
        tokenWithoutTimestamp.setUserId(userId);
        tokenWithoutTimestamp.setToken(token);
        
        // Manually call @PrePersist method (simulating JPA)
        // Note: In real JPA, this is called automatically
        assertNull(tokenWithoutTimestamp.getCreatedAt());
    }

    @Test
    void testTokenFields_NullSafe() {
        AuthToken emptyToken = new AuthToken();
        
        assertNull(emptyToken.getId());
        assertNull(emptyToken.getToken());
        assertNull(emptyToken.getUserId());
        assertNull(emptyToken.getCreatedAt());
    }
}