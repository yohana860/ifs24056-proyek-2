package org.delcom.app.configs;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SecurityConfigTest {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Test
    @DisplayName("PasswordEncoder bean tersedia")
    void passwordEncoder_BeanIsAvailable() {
        assertNotNull(passwordEncoder);
        
        String rawPassword = "testPassword123";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        
        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    @DisplayName("AuthenticationManager bean tersedia")
    void authenticationManager_BeanIsAvailable() {
        assertNotNull(authenticationManager);
    }

    @Test
    @DisplayName("PasswordEncoder menggunakan BCrypt")
    void passwordEncoder_UsesBCrypt() {
        String password = "myPassword";
        String encoded = passwordEncoder.encode(password);
        
        // BCrypt hash always starts with $2a$, $2b$, or $2y$
        assertTrue(encoded.startsWith("$2a$") || 
                   encoded.startsWith("$2b$") || 
                   encoded.startsWith("$2y$"));
    }

    @Test
    @DisplayName("Password yang sama menghasilkan hash yang berbeda")
    void passwordEncoder_SamePasswordProducesDifferentHashes() {
        String password = "samePassword";
        String hash1 = passwordEncoder.encode(password);
        String hash2 = passwordEncoder.encode(password);
        
        // BCrypt produces different hashes for the same password due to salt
        assertNotEquals(hash1, hash2);
        
        // But both should match the original password
        assertTrue(passwordEncoder.matches(password, hash1));
        assertTrue(passwordEncoder.matches(password, hash2));
    }
}