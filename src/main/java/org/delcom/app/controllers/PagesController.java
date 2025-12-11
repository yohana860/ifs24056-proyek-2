package org.delcom.app.controllers;

import org.delcom.app.configs.CustomUserDetails;
import org.delcom.app.entities.User;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PagesController {

    /**
     * Helper method untuk extract User dari Authentication
     */
    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() 
            || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails) {
            return ((CustomUserDetails) principal).getUser();
        }
        
        return null;
    }

    /**
     * Halaman Stok Pupuk (list lengkap)
     */
    @GetMapping("/fertilizers")
    public String stockPage(Model model) {
        User authUser = getAuthenticatedUser();
        if (authUser == null) {
            return "redirect:/auth/login";
        }
        
        model.addAttribute("auth", authUser);
        model.addAttribute("pageTitle", "Stok Pupuk");
        
        // Redirect ke dashboard karena stok pupuk ditampilkan di dashboard
        return "redirect:/";
    }

    /**
     * Halaman Laporan
     */
    @GetMapping("/reports")
    public String reportsPage(Model model) {
        User authUser = getAuthenticatedUser();
        if (authUser == null) {
            return "redirect:/auth/login";
        }
        
        model.addAttribute("auth", authUser);
        model.addAttribute("pageTitle", "Laporan");
        
        // Return view untuk halaman laporan (buat halaman placeholder)
        return "pages/reports";
    }

    /**
     * Halaman Supplier
     */
    @GetMapping("/suppliers")
    public String suppliersPage(Model model) {
        User authUser = getAuthenticatedUser();
        if (authUser == null) {
            return "redirect:/auth/login";
        }
        
        model.addAttribute("auth", authUser);
        model.addAttribute("pageTitle", "Supplier");
        
        // Return view untuk halaman supplier (buat halaman placeholder)
        return "pages/suppliers";
    }

    /**
     * Halaman Pengaturan
     */
    @GetMapping("/settings")
    public String settingsPage(Model model) {
        User authUser = getAuthenticatedUser();
        if (authUser == null) {
            return "redirect:/auth/login";
        }
        
        model.addAttribute("auth", authUser);
        model.addAttribute("pageTitle", "Pengaturan");
        
        // Return view untuk halaman pengaturan (buat halaman placeholder)
        return "pages/settings";
    }
}