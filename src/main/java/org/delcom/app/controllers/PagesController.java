package org.delcom.app.controllers;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import org.delcom.app.configs.CustomUserDetails;
import org.delcom.app.entities.Fertilizer;
import org.delcom.app.entities.User;
import org.delcom.app.services.FertilizerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PagesController {

    @Autowired
    private FertilizerService fertilizerService;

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

    // ... (Method stockPage tetap sama)

    @GetMapping("/reports")
    public String reportsPage(Model model) {
        User authUser = getAuthenticatedUser();
        if (authUser == null) return "redirect:/auth/login";

        UUID userId = authUser.getId();
        List<Fertilizer> fertilizers = fertilizerService.getAllFertilizers(userId, null);
        
        double totalValue = 0;
        int lowStockCount = 0;
        int expiringSoonCount = 0;
        LocalDate today = LocalDate.now();

        for (Fertilizer f : fertilizers) {
            double price = (f.getPrice() != null) ? f.getPrice() : 0.0;
            int stock = (f.getStock() != null) ? f.getStock() : 0;

            totalValue += (price * stock);

            if (stock < 10) lowStockCount++;

            if (f.getExpiryDate() != null) {
                long daysUntilExpiry = ChronoUnit.DAYS.between(today, f.getExpiryDate());
                if (daysUntilExpiry >= 0 && daysUntilExpiry <= 30) {
                    expiringSoonCount++;
                }
            }
        }

        model.addAttribute("auth", authUser);
        model.addAttribute("pageTitle", "Laporan");
        model.addAttribute("fertilizers", fertilizers);
        model.addAttribute("totalValue", totalValue);
        model.addAttribute("lowStockCount", lowStockCount);
        model.addAttribute("expiringSoonCount", expiringSoonCount);
        
        // Pastikan file reports.html ada di folder: src/main/resources/templates/pages/
        return "pages/reports"; 
    }

    @GetMapping("/settings")
    public String settingsPage(Model model) {
        User authUser = getAuthenticatedUser();
        if (authUser == null) return "redirect:/auth/login";
        
        // PERBAIKAN: Ambil data total pupuk agar tidak error di HTML
        UUID userId = authUser.getId();
        List<Fertilizer> fertilizers = fertilizerService.getAllFertilizers(userId, null);
        int totalFertilizers = fertilizers.size();

        model.addAttribute("auth", authUser);
        model.addAttribute("pageTitle", "Pengaturan");
        model.addAttribute("totalFertilizers", totalFertilizers); // Kirim data ini!
        
        // Pastikan file settings.html ada di folder: src/main/resources/templates/pages/
        return "pages/settings";
    }
}