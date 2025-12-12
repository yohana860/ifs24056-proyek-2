package org.delcom.app.configs;

import org.delcom.app.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomUserDetailsTest {

    private CustomUserDetails customUserDetails;
    private User mockUser;

    @BeforeEach
    void setUp() {
        // 1. Kita Mock object User (karena CustomUserDetails butuh object User)
        mockUser = mock(User.class);
        
        // 2. Kita tentukan perilaku mock objectnya
        when(mockUser.getEmail()).thenReturn("test@example.com");
        when(mockUser.getPassword()).thenReturn("rahasia123");

        // 3. Inisialisasi CustomUserDetails dengan mockUser
        customUserDetails = new CustomUserDetails(mockUser);
    }

    @Test
    @DisplayName("Test getAuthorities: Harus return ROLE_USER")
    void testGetAuthorities() {
        // Act
        Collection<? extends GrantedAuthority> authorities = customUserDetails.getAuthorities();

        // Assert
        assertNotNull(authorities);
        assertEquals(1, authorities.size(), "Harus punya 1 role");
        
        // Cek isi rolenya apakah "ROLE_USER"
        String role = authorities.iterator().next().getAuthority();
        assertEquals("ROLE_USER", role);
    }

    @Test
    @DisplayName("Test getPassword: Harus ambil dari User entity")
    void testGetPassword() {
        // Act & Assert
        assertEquals("rahasia123", customUserDetails.getPassword());
        
        // Verifikasi bahwa method getPassword() milik object User benar-benar dipanggil
        verify(mockUser, times(1)).getPassword();
    }

    @Test
    @DisplayName("Test getUsername: Harus return Email dari User entity")
    void testGetUsername() {
        // Di class Anda: getUsername() me-return user.getEmail()
        
        // Act & Assert
        assertEquals("test@example.com", customUserDetails.getUsername());
        
        // Verifikasi bahwa method getEmail() milik object User benar-benar dipanggil
        verify(mockUser, times(1)).getEmail();
    }

    @Test
    @DisplayName("Test getUser: Harus mengembalikan object User asli")
    void testGetUser() {
        // Act
        User resultUser = customUserDetails.getUser();

        // Assert
        assertEquals(mockUser, resultUser);
    }

    @Test
    @DisplayName("Test Boolean Methods (Account Status)")
    void testAccountStatusMethods() {
        // Karena di kode Anda semua di-hardcode return true, 
        // kita test semuanya sekaligus.
        
        assertTrue(customUserDetails.isAccountNonExpired(), "AccountNonExpired harus true");
        assertTrue(customUserDetails.isAccountNonLocked(), "AccountNonLocked harus true");
        assertTrue(customUserDetails.isCredentialsNonExpired(), "CredentialsNonExpired harus true");
        assertTrue(customUserDetails.isEnabled(), "Enabled harus true");
    }
}