package org.delcom.app.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.delcom.app.configs.AuthContext;
import org.delcom.app.entities.AuthToken;
import org.delcom.app.entities.User;
import org.delcom.app.services.AuthTokenService;
import org.delcom.app.services.UserService;
import org.delcom.app.utils.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private UserService userService;

    @Mock
    private AuthTokenService authTokenService;

    @Mock
    private AuthContext authContext;

    private UserController userController;
    private User testUser;
    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        passwordEncoder = new BCryptPasswordEncoder();
        
        userController = new UserController(userService, authTokenService);
        userController.authContext = authContext;
        
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("password123"));
    }

    @Test
    void testRegisterUser_Success() throws Exception {
        User newUser = new User("New User", "newuser@example.com", "password123");
        
        when(userService.getUserByEmail(anyString())).thenReturn(null);
        when(userService.createUser(anyString(), anyString(), anyString())).thenReturn(testUser);

        String jsonRequest = "{\"name\":\"New User\",\"email\":\"newuser@example.com\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Berhasil melakukan pendaftaran"))
                .andExpect(jsonPath("$.data.id").exists());

        verify(userService).getUserByEmail("newuser@example.com");
        verify(userService).createUser(eq("New User"), eq("newuser@example.com"), anyString());
    }

    @Test
    void testRegisterUser_InvalidName() throws Exception {
        String jsonRequest = "{\"name\":\"\",\"email\":\"test@example.com\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Data nama tidak valid"));
    }

    @Test
    void testRegisterUser_InvalidEmail() throws Exception {
        String jsonRequest = "{\"name\":\"Test\",\"email\":\"\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Data email tidak valid"));
    }

    @Test
    void testRegisterUser_InvalidPassword() throws Exception {
        String jsonRequest = "{\"name\":\"Test\",\"email\":\"test@example.com\",\"password\":\"\"}";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Data password tidak valid"));
    }

    @Test
    void testRegisterUser_EmailAlreadyExists() throws Exception {
        when(userService.getUserByEmail(anyString())).thenReturn(testUser);

        String jsonRequest = "{\"name\":\"Test\",\"email\":\"test@example.com\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Pengguna sudah terdaftar dengan email ini"));
    }

    @Test
    void testLoginUser_Success() throws Exception {
        when(userService.getUserByEmail(anyString())).thenReturn(testUser);
        when(authTokenService.findUserToken(any(UUID.class), anyString())).thenReturn(null);
        when(authTokenService.createAuthToken(any(AuthToken.class))).thenReturn(new AuthToken());

        String jsonRequest = "{\"email\":\"test@example.com\",\"password\":\"password123\"}";

        try (MockedStatic<JwtUtil> jwtUtilMock = mockStatic(JwtUtil.class)) {
            jwtUtilMock.when(() -> JwtUtil.generateToken(any(UUID.class))).thenReturn("test-jwt-token");

            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonRequest))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("success"))
                    .andExpect(jsonPath("$.message").value("Login berhasil"))
                    .andExpect(jsonPath("$.data.authToken").value("test-jwt-token"));
        }

        verify(userService).getUserByEmail("test@example.com");
        verify(authTokenService).createAuthToken(any(AuthToken.class));
    }

    @Test
    void testLoginUser_InvalidEmail() throws Exception {
        String jsonRequest = "{\"email\":\"\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Data tidak valid"));
    }

    @Test
    void testLoginUser_UserNotFound() throws Exception {
        when(userService.getUserByEmail(anyString())).thenReturn(null);

        String jsonRequest = "{\"email\":\"notfound@example.com\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Email atau password salah"));
    }

    @Test
    void testLoginUser_WrongPassword() throws Exception {
        when(userService.getUserByEmail(anyString())).thenReturn(testUser);

        String jsonRequest = "{\"email\":\"test@example.com\",\"password\":\"wrongpassword\"}";

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Email atau password salah"));
    }

    @Test
    void testGetUserInfo_Success() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);

        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.user.email").value("test@example.com"));
    }

    @Test
    void testGetUserInfo_Unauthenticated() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);

        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value("fail"));
    }

    @Test
    void testUpdateUser_Success() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);
        when(userService.updateUser(any(UUID.class), anyString(), anyString())).thenReturn(testUser);

        String jsonRequest = "{\"name\":\"Updated Name\",\"email\":\"updated@example.com\"}";

        mockMvc.perform(put("/api/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("User berhasil diupdate"));
    }

    @Test
    void testUpdateUser_InvalidName() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);

        String jsonRequest = "{\"name\":\"\",\"email\":\"test@example.com\"}";

        mockMvc.perform(put("/api/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Data nama tidak valid"));
    }

    @Test
    void testUpdateUserPassword_Success() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);
        when(userService.updatePassword(any(UUID.class), anyString())).thenReturn(testUser);

        Map<String, String> passwordPayload = new HashMap<>();
        passwordPayload.put("password", "password123");
        passwordPayload.put("newPassword", "newPassword123");

        mockMvc.perform(put("/api/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordPayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Password berhasil diupdate"));

        verify(authTokenService).deleteAuthToken(any(UUID.class));
    }

    @Test
    void testUpdateUserPassword_WrongOldPassword() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);

        Map<String, String> passwordPayload = new HashMap<>();
        passwordPayload.put("password", "wrongPassword");
        passwordPayload.put("newPassword", "newPassword123");

        mockMvc.perform(put("/api/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordPayload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("fail"))
                .andExpect(jsonPath("$.message").value("Konfirmasi password tidak cocok"));
    }
}