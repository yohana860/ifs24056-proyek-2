package org.delcom.app.interceptors;

import org.delcom.app.configs.AuthContext;
import org.delcom.app.entities.AuthToken;
import org.delcom.app.entities.User;
import org.delcom.app.services.AuthTokenService;
import org.delcom.app.services.UserService;
import org.delcom.app.utils.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthInterceptorTest {

    @Mock private AuthContext authContext;
    @Mock private AuthTokenService authTokenService;
    @Mock private UserService userService;
    @InjectMocks private AuthInterceptor authInterceptor;

    private MockedStatic<JwtUtil> jwtUtilMock;

    @BeforeEach
    void setUp() {
        jwtUtilMock = mockStatic(JwtUtil.class);
    }

    @AfterEach
    void tearDown() {
        jwtUtilMock.close();
    }

    @Test
    void testPreHandle_ValidToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/data");
        request.addHeader("Authorization", "Bearer valid.token");
        MockHttpServletResponse response = new MockHttpServletResponse();

        UUID userId = UUID.randomUUID();
        
        jwtUtilMock.when(() -> JwtUtil.validateToken("valid.token", true)).thenReturn(true);
        jwtUtilMock.when(() -> JwtUtil.extractUserId("valid.token")).thenReturn(userId);

        // PERBAIKAN: Isi userId ke dalam object AuthToken yang dikembalikan mock
        AuthToken mockToken = new AuthToken();
        mockToken.setUserId(userId); 
        when(authTokenService.findUserToken(userId, "valid.token")).thenReturn(mockToken);
        
        when(userService.getUserById(userId)).thenReturn(new User());

        boolean result = authInterceptor.preHandle(request, response, new Object());
        
        assertTrue(result);
        verify(authContext).setAuthUser(any(User.class));
    }
    
    // ... (Test method lain tetap sama) ...
    @Test
    void testPreHandle_PublicEndpoint() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/auth/login");
        assertTrue(authInterceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
    }

    @Test
    void testPreHandle_NoToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/data");
        assertFalse(authInterceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
    }
}