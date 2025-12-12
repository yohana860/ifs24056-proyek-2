package org.delcom.app.controllers;

import org.delcom.app.configs.CustomUserDetails;
import org.delcom.app.entities.Fertilizer;
import org.delcom.app.entities.User;
import org.delcom.app.services.FertilizerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagesControllerTest {

    @Mock private FertilizerService fertilizerService;
    @Mock private Model model;
    @Mock private SecurityContext securityContext;
    @Mock private Authentication authentication;
    
    @InjectMocks private PagesController pagesController;

    private User authUser;

    @BeforeEach
    void setUp() {
        authUser = new User("Test", "test@mail.com", "pass");
        authUser.setId(UUID.randomUUID());
    }

    private void mockAuthenticatedUser() {
        CustomUserDetails userDetails = new CustomUserDetails(authUser);
        // Kita mock Authentication agar isAuthenticated() return true dan Principal benar
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    @Test
    void testReportsPage_Calculations() {
        mockAuthenticatedUser(); // Setup auth sukses

        Fertilizer f1 = new Fertilizer(); f1.setPrice(100.0); f1.setStock(10); f1.setExpiryDate(LocalDate.now().plusDays(5));
        Fertilizer f2 = new Fertilizer(); f2.setPrice(200.0); f2.setStock(5); f2.setExpiryDate(LocalDate.now().plusDays(100));

        when(fertilizerService.getAllFertilizers(authUser.getId(), null)).thenReturn(Arrays.asList(f1, f2));

        String viewName = pagesController.reportsPage(model);

        assertEquals("pages/reports", viewName);
        verify(model).addAttribute("totalValue", 2000.0);
    }

    @Test
    void testSettingsPage_Success() {
        mockAuthenticatedUser(); // Setup auth sukses
        when(fertilizerService.getAllFertilizers(authUser.getId(), null)).thenReturn(Collections.emptyList());

        String viewName = pagesController.settingsPage(model);
        assertEquals("pages/settings", viewName);
    }
    
    @Test
    void testNotAuthenticated() {
        // Setup context kosong/null
        SecurityContextHolder.clearContext();
        
        String viewName = pagesController.reportsPage(model);
        assertEquals("redirect:/auth/login", viewName);
    }
}