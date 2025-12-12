package org.delcom.app.services;

import org.delcom.app.entities.AuthToken;
import org.delcom.app.repositories.AuthTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuthTokenServiceTest {

    @Mock private AuthTokenRepository authTokenRepository;
    private AuthTokenService authTokenService;

    @BeforeEach
    void setUp() {
        authTokenService = new AuthTokenService(authTokenRepository);
    }

    @Test
    void testFindUserToken() {
        UUID userId = UUID.randomUUID();
        authTokenService.findUserToken(userId, "token");
        verify(authTokenRepository).findUserToken(userId, "token");
    }

    @Test
    void testCreateAuthToken() {
        AuthToken token = new AuthToken();
        authTokenService.createAuthToken(token);
        verify(authTokenRepository).save(token);
    }

    @Test
    void testDeleteAuthToken() {
        UUID userId = UUID.randomUUID();
        authTokenService.deleteAuthToken(userId);
        verify(authTokenRepository).deleteByUserId(userId);
    }
}