package org.delcom.app.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.delcom.app.configs.AuthContext;
import org.delcom.app.entities.AuthToken;
import org.delcom.app.entities.User;
import org.delcom.app.services.AuthTokenService;
import org.delcom.app.services.UserService;
import org.delcom.app.utils.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock private UserService userService;
    @Mock private AuthTokenService authTokenService;
    @Mock private AuthContext authContext;

    private UserController userController;
    private User testUser;
    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        passwordEncoder = new BCryptPasswordEncoder();
        
        // PERBAIKAN: Masukkan authContext ke constructor
        userController = new UserController(userService, authTokenService, authContext);
        
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        // Password asli di DB (Mock) adalah hash dari "password123"
        testUser.setPassword(passwordEncoder.encode("password123"));
    }

    // ================= REGISTER =================

    @Test
    void testRegister_Success() throws Exception {
        when(userService.getUserByEmail(anyString())).thenReturn(null);
        when(userService.createUser(anyString(), anyString(), anyString())).thenReturn(testUser);

        String json = "{\"name\":\"User\",\"email\":\"u@e.com\",\"password\":\"p\"}";
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
    }

    @Test
    void testRegister_InvalidName() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":null,\"email\":\"e@e.com\",\"password\":\"p\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"e@e.com\",\"password\":\"p\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testRegister_InvalidEmail() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"N\",\"email\":null,\"password\":\"p\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"N\",\"email\":\"\",\"password\":\"p\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testRegister_InvalidPassword() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"N\",\"email\":\"e@e.com\",\"password\":null}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"N\",\"email\":\"e@e.com\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testRegister_EmailExists() throws Exception {
        when(userService.getUserByEmail(anyString())).thenReturn(testUser);
        String json = "{\"name\":\"U\",\"email\":\"e@e.com\",\"password\":\"p\"}";
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    // ================= LOGIN =================

    @Test
    void testLogin_Success() throws Exception {
        when(userService.getUserByEmail(anyString())).thenReturn(testUser);
        when(authTokenService.findUserToken(any(), anyString())).thenReturn(null);
        when(authTokenService.createAuthToken(any())).thenReturn(new AuthToken());

        try (MockedStatic<JwtUtil> jwt = mockStatic(JwtUtil.class)) {
            jwt.when(() -> JwtUtil.generateToken(any())).thenReturn("token");
            
            // FIX: Gunakan password "password123" agar cocok dengan hash di setUp()
            String validLoginJson = "{\"email\":\"test@example.com\",\"password\":\"password123\"}";
            
            mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                    .content(validLoginJson))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void testLogin_InvalidEmail() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":null,\"password\":\"p\"}")).andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"\",\"password\":\"p\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void testLogin_InvalidPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"e@e.com\",\"password\":null}")).andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"e@e.com\",\"password\":\"\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void testLogin_UserNotFound_Or_WrongPass() throws Exception {
        when(userService.getUserByEmail(anyString())).thenReturn(null);
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"x@x.com\",\"password\":\"p\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testLogin_WrongPasswordMatch() throws Exception {
        when(userService.getUserByEmail(anyString())).thenReturn(testUser);
        // Password "wrong" tidak cocok -> 400 Bad Request
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"e@e.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testLogin_DeleteOldToken_And_CreateFail() throws Exception {
        when(userService.getUserByEmail(anyString())).thenReturn(testUser);
        when(authTokenService.findUserToken(any(), anyString())).thenReturn(new AuthToken()); 
        when(authTokenService.createAuthToken(any())).thenReturn(null); // Return NULL -> 500 Error

        try (MockedStatic<JwtUtil> jwt = mockStatic(JwtUtil.class)) {
            jwt.when(() -> JwtUtil.generateToken(any())).thenReturn("token");
            
            // FIX: Password harus BENAR dulu supaya lolos ke tahap pembuatan token
            String validLoginJson = "{\"email\":\"test@example.com\",\"password\":\"password123\"}";
            
            mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                    .content(validLoginJson))
                    .andExpect(status().isInternalServerError());
        }
        verify(authTokenService).deleteAuthToken(any());
    }

    // ================= GET USER =================

    @Test
    void testGetMe() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);
        mockMvc.perform(get("/api/users/me")).andExpect(status().isOk());
        assertNull(testUser.getPassword());
    }

    @Test
    void testGetMe_Unauthorized() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);
        mockMvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
    }

    // ================= UPDATE USER =================

    @Test
    void testUpdateUser_Success() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);
        when(userService.updateUser(any(), anyString(), anyString())).thenReturn(testUser);

        mockMvc.perform(put("/api/users/me").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"U\",\"email\":\"e@e.com\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateUser_InvalidInputs() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);

        mockMvc.perform(put("/api/users/me").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":null,\"email\":\"e@e.com\"}")).andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/users/me").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"e@e.com\"}")).andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/users/me").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"U\",\"email\":null}")).andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/users/me").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"U\",\"email\":\"\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateUser_NotFound() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);
        when(userService.updateUser(any(), anyString(), anyString())).thenReturn(null);

        mockMvc.perform(put("/api/users/me").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"U\",\"email\":\"e@e.com\"}"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void testUpdateUser_Unauthorized() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);
        mockMvc.perform(put("/api/users/me").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    // ================= UPDATE PASSWORD =================

    @Test
    void testUpdatePass_Success() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);
        when(userService.updatePassword(any(), anyString())).thenReturn(testUser);

        // Password lama "password123" sesuai dengan Mock DB
        String json = "{\"password\":\"password123\",\"newPassword\":\"new123\"}";
        mockMvc.perform(put("/api/users/me/password").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
        verify(authTokenService).deleteAuthToken(any());
    }

    @Test
    void testUpdatePass_InvalidInputs() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);

        mockMvc.perform(put("/api/users/me/password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":null,\"newPassword\":\"n\"}")).andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/users/me/password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":\"\",\"newPassword\":\"n\"}")).andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/users/me/password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":\"o\",\"newPassword\":null}")).andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/users/me/password").contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":\"o\",\"newPassword\":\"\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void testUpdatePass_WrongOld() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);
        
        String json = "{\"password\":\"WRONG\",\"newPassword\":\"n\"}";
        mockMvc.perform(put("/api/users/me/password").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdatePass_UserNotFound() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(true);
        when(authContext.getAuthUser()).thenReturn(testUser);
        when(userService.updatePassword(any(), anyString())).thenReturn(null);

        String json = "{\"password\":\"password123\",\"newPassword\":\"n\"}";
        mockMvc.perform(put("/api/users/me/password").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void testUpdatePass_Unauthorized() throws Exception {
        when(authContext.isAuthenticated()).thenReturn(false);
        mockMvc.perform(put("/api/users/me/password").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }
}