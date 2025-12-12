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

    @Test
    void testRegisterUser_Success() {
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArguments()[0]);

        User u = userService.registerUser("Name", "a@b.com", "pass");
        
        assertNotNull(u);
        assertEquals("encoded", u.getPassword());
    }

    @Test
    void testRegisterUser_Duplicate() {
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(new User()));
        assertThrows(IllegalArgumentException.class, () -> userService.registerUser("Name", "a@b.com", "pass"));
    }

    @Test
    void testUpdateUser_EmailConflict() {
        UUID id = UUID.randomUUID();
        User existing = new User("Name", "old@mail.com", "p");
        
        when(userRepository.findById(id)).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("taken@mail.com")).thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(id, "New Name", "taken@mail.com"));
    }

    @Test
    void testLoadUserByUsername_NotFound() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> userService.loadUserByUsername("missing"));
    }
    
    @Test
    void testLoadUserByUsername_Success() {
        User u = new User("Name", "mail@test.com", "pass");
        when(userRepository.findByEmail("mail@test.com")).thenReturn(Optional.of(u));
        UserDetails ud = userService.loadUserByUsername("mail@test.com");
        assertNotNull(ud);
        assertEquals(u.getEmail(), ud.getUsername());
    }
}