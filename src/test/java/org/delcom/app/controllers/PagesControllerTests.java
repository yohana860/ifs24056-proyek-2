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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PagesControllerTest {

    private MockMvc mockMvc;

    @Mock
    private FertilizerService fertilizerService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private PagesController pagesController;

    private User testUser;
    private List<Fertilizer> testFertilizers;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(pagesController).build();

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");

        // Setup fertilizers
        Fertilizer fertilizer1 = new Fertilizer();
        fertilizer1.setId(UUID.randomUUID());
        fertilizer1.setName("Pupuk Urea");
        fertilizer1.setType("Organik");
        fertilizer1.setStock(5); // Low stock
        fertilizer1.setPrice(50000.0);
        fertilizer1.setSupplier("PT Pertani");
        fertilizer1.setExpiryDate(LocalDate.now().plusDays(15)); // Expiring soon
        fertilizer1.setDescription("Pupuk untuk tanaman padi");

        Fertilizer fertilizer2 = new Fertilizer();
        fertilizer2.setId(UUID.randomUUID());
        fertilizer2.setName("Pupuk NPK");
        fertilizer2.setType("Kimia");
        fertilizer2.setStock(100);
        fertilizer2.setPrice(75000.0);
        fertilizer2.setSupplier("PT Agro");
        fertilizer2.setExpiryDate(LocalDate.now().plusMonths(6));
        fertilizer2.setDescription("Pupuk NPK lengkap");

        testFertilizers = Arrays.asList(fertilizer1, fertilizer2);
    }

    private void setupAuthentication() {
        CustomUserDetails userDetails = new CustomUserDetails(testUser);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void testReportsPage_Success() throws Exception {
        setupAuthentication();
        when(fertilizerService.getAllFertilizers(any(UUID.class), isNull())).thenReturn(testFertilizers);

        mockMvc.perform(get("/reports"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/reports"))
                .andExpect(model().attributeExists("auth"))
                .andExpect(model().attributeExists("pageTitle"))
                .andExpect(model().attributeExists("fertilizers"))
                .andExpect(model().attributeExists("totalValue"))
                .andExpect(model().attributeExists("lowStockCount"))
                .andExpect(model().attributeExists("expiringSoonCount"));

        verify(fertilizerService).getAllFertilizers(any(UUID.class), isNull());
    }

    @Test
    void testReportsPage_WithLowStockAndExpiring() throws Exception {
        setupAuthentication();
        when(fertilizerService.getAllFertilizers(any(UUID.class), isNull())).thenReturn(testFertilizers);

        mockMvc.perform(get("/reports"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("lowStockCount", 1)) // fertilizer1 has stock < 10
                .andExpect(model().attribute("expiringSoonCount", 1)); // fertilizer1 expires in 15 days

        verify(fertilizerService).getAllFertilizers(any(UUID.class), isNull());
    }

    @Test
    void testReportsPage_EmptyFertilizers() throws Exception {
        setupAuthentication();
        when(fertilizerService.getAllFertilizers(any(UUID.class), isNull())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/reports"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalValue", 0.0))
                .andExpect(model().attribute("lowStockCount", 0))
                .andExpect(model().attribute("expiringSoonCount", 0));
    }

    @Test
    void testReportsPage_Unauthenticated() throws Exception {
        when(authentication.isAuthenticated()).thenReturn(false);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(get("/reports"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void testSettingsPage_Success() throws Exception {
        setupAuthentication();
        when(fertilizerService.getAllFertilizers(any(UUID.class), isNull())).thenReturn(testFertilizers);

        mockMvc.perform(get("/settings"))
                .andExpect(status().isOk())
                .andExpect(view().name("pages/settings"))
                .andExpect(model().attributeExists("auth"))
                .andExpect(model().attributeExists("pageTitle"))
                .andExpect(model().attributeExists("totalFertilizers"))
                .andExpect(model().attribute("totalFertilizers", 2));

        verify(fertilizerService).getAllFertilizers(any(UUID.class), isNull());
    }

    @Test
    void testSettingsPage_Unauthenticated() throws Exception {
        when(authentication.isAuthenticated()).thenReturn(false);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(get("/settings"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));
    }
}