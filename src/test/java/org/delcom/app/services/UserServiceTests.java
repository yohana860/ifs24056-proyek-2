package org.delcom.app.services;

import org.delcom.app.entities.User;
import org.delcom.app.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordEncoder);
    }

    // ==================== registerUser Tests ====================
    @Test
    void testRegisterUser_Success() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.registerUser("John Doe", "test@example.com", "password123");
        
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("encodedPassword", result.getPassword());
        
        verify(userRepository).findByEmail("test@example.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegisterUser_DuplicateEmail() {
        User existingUser = new User();
        when(userRepository.findByEmail("duplicate@example.com")).thenReturn(Optional.of(existingUser));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> userService.registerUser("Jane Doe", "duplicate@example.com", "password"));
        
        assertEquals("Email sudah terdaftar", exception.getMessage());
        verify(userRepository).findByEmail("duplicate@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    // ==================== createUser Tests ====================
    @Test
    void testCreateUser_Success() {
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser("Alice", "new@example.com", "pass123");
        
        assertNotNull(result);
        assertEquals("Alice", result.getName());
        assertEquals("new@example.com", result.getEmail());
        verify(userRepository).save(any(User.class));
    }

    // ==================== loadUserByUsername Tests ====================
    @Test
    void testLoadUserByUsername_Success() {
        User user = new User("Bob", "bob@example.com", "hashedPass");
        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(user));

        UserDetails userDetails = userService.loadUserByUsername("bob@example.com");
        
        assertNotNull(userDetails);
        assertEquals("bob@example.com", userDetails.getUsername());
        verify(userRepository).findByEmail("bob@example.com");
    }

    @Test
    void testLoadUserByUsername_NotFound() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class,
            () -> userService.loadUserByUsername("notfound@example.com"));
        
        assertTrue(exception.getMessage().contains("User tidak ditemukan"));
        verify(userRepository).findByEmail("notfound@example.com");
    }

    // ==================== getUserById Tests ====================
    @Test
    void testGetUserById_Found() {
        UUID userId = UUID.randomUUID();
        User user = new User("Charlie", "charlie@example.com", "pass");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        User result = userService.getUserById(userId);
        
        assertNotNull(result);
        assertEquals("Charlie", result.getName());
        verify(userRepository).findById(userId);
    }

    @Test
    void testGetUserById_NotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        User result = userService.getUserById(userId);
        
        assertNull(result);
        verify(userRepository).findById(userId);
    }

    // ==================== getUserByEmail Tests ====================
    @Test
    void testGetUserByEmail_Found() {
        User user = new User("David", "david@example.com", "pass");
        when(userRepository.findByEmail("david@example.com")).thenReturn(Optional.of(user));

        User result = userService.getUserByEmail("david@example.com");
        
        assertNotNull(result);
        assertEquals("David", result.getName());
        verify(userRepository).findByEmail("david@example.com");
    }

    @Test
    void testGetUserByEmail_NotFound() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        User result = userService.getUserByEmail("notfound@example.com");
        
        assertNull(result);
        verify(userRepository).findByEmail("notfound@example.com");
    }

    // ==================== isEmailExists Tests ====================
    @Test
    void testIsEmailExists_True() {
        User user = new User();
        when(userRepository.findByEmail("exists@example.com")).thenReturn(Optional.of(user));

        boolean result = userService.isEmailExists("exists@example.com");
        
        assertTrue(result);
        verify(userRepository).findByEmail("exists@example.com");
    }

    @Test
    void testIsEmailExists_False() {
        when(userRepository.findByEmail("notexists@example.com")).thenReturn(Optional.empty());

        boolean result = userService.isEmailExists("notexists@example.com");
        
        assertFalse(result);
        verify(userRepository).findByEmail("notexists@example.com");
    }

    // ==================== updateUser Tests ====================
    @Test
    void testUpdateUser_Success_SameEmail() {
        UUID userId = UUID.randomUUID();
        User existingUser = new User("OldName", "user@example.com", "pass");
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser(userId, "NewName", "user@example.com");
        
        assertNotNull(result);
        assertEquals("NewName", result.getName());
        assertEquals("user@example.com", result.getEmail());
        verify(userRepository).save(any(User.class));
        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void testUpdateUser_Success_NewEmail() {
        UUID userId = UUID.randomUUID();
        User existingUser = new User("Name", "old@example.com", "pass");
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser(userId, "Name", "new@example.com");
        
        assertNotNull(result);
        assertEquals("new@example.com", result.getEmail());
        verify(userRepository).findByEmail("new@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testUpdateUser_UserNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        User result = userService.updateUser(userId, "Name", "email@example.com");
        
        assertNull(result);
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testUpdateUser_EmailAlreadyTaken() {
        UUID userId = UUID.randomUUID();
        User existingUser = new User("Name", "old@example.com", "pass");
        User anotherUser = new User("Another", "taken@example.com", "pass");
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.findByEmail("taken@example.com")).thenReturn(Optional.of(anotherUser));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> userService.updateUser(userId, "Name", "taken@example.com"));
        
        assertEquals("Email sudah digunakan", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    // ==================== updatePassword Tests ====================
    @Test
    void testUpdatePassword_Success() {
        UUID userId = UUID.randomUUID();
        User user = new User("Name", "email@example.com", "oldPass");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPassword")).thenReturn("encodedNewPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updatePassword(userId, "newPassword");
        
        assertNotNull(result);
        assertEquals("encodedNewPassword", result.getPassword());
        verify(passwordEncoder).encode("newPassword");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testUpdatePassword_UserNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        User result = userService.updatePassword(userId, "newPassword");
        
        assertNull(result);
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any(User.class));
    }

    // ==================== deleteUser Tests ====================
    @Test
    void testDeleteUser_Success() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(true);
        doNothing().when(userRepository).deleteById(userId);

        boolean result = userService.deleteUser(userId);
        
        assertTrue(result);
        verify(userRepository).existsById(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    void testDeleteUser_NotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(false);

        boolean result = userService.deleteUser(userId);
        
        assertFalse(result);
        verify(userRepository).existsById(userId);
        verify(userRepository, never()).deleteById(any());
    }

    // ==================== verifyPassword Tests ====================
    @Test
    void testVerifyPassword_PasswordMatches() {
        when(passwordEncoder.matches("rawPassword", "encodedPassword")).thenReturn(true);

        boolean result = userService.verifyPassword("rawPassword", "encodedPassword");
        
        assertTrue(result);
        verify(passwordEncoder).matches("rawPassword", "encodedPassword");
    }

    @Test
    void testVerifyPassword_PasswordDoesNotMatch() {
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        boolean result = userService.verifyPassword("wrongPassword", "encodedPassword");
        
        assertFalse(result);
        verify(passwordEncoder).matches("wrongPassword", "encodedPassword");
    }
}