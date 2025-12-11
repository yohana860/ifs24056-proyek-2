package org.delcom.app.views;

import org.delcom.app.dto.FertilizerForm;
import org.delcom.app.entities.Fertilizer;
import org.delcom.app.entities.User;
import org.delcom.app.configs.CustomUserDetails;
import org.delcom.app.services.FertilizerService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class IndexView {

    private final FertilizerService fertilizerService;

    public IndexView(FertilizerService fertilizerService) {
        this.fertilizerService = fertilizerService;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String search, Model model) {
        // Autentikasi user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if ((authentication instanceof AnonymousAuthenticationToken) || authentication == null) {
            return "redirect:/auth/login";
        }

        // Extract User dari CustomUserDetails
        Object principal = authentication.getPrincipal();
        User authUser;
        
        if (principal instanceof CustomUserDetails) {
            authUser = ((CustomUserDetails) principal).getUser();
        } else {
            return "redirect:/auth/login";
        }

        model.addAttribute("auth", authUser);

        // Ambil semua fertilizers
        List<Fertilizer> fertilizers = fertilizerService.getAllFertilizers(authUser.getId(), search);
        model.addAttribute("fertilizers", fertilizers);

        // Statistik
        Double totalValue = fertilizerService.getTotalStockValue(authUser.getId());
        Long totalStock = fertilizerService.getTotalStock(authUser.getId());
        List<Fertilizer> lowStock = fertilizerService.getLowStockFertilizers(authUser.getId());
        List<Fertilizer> expiringSoon = fertilizerService.getExpiringSoonFertilizers(authUser.getId());

        model.addAttribute("totalValue", totalValue != null ? totalValue : 0.0);
        model.addAttribute("totalStock", totalStock != null ? totalStock : 0L);
        model.addAttribute("lowStockCount", lowStock.size());
        model.addAttribute("expiringSoonCount", expiringSoon.size());

        // Form untuk modal - PENTING: Harus selalu ada!
        FertilizerForm fertilizerForm = new FertilizerForm();
        model.addAttribute("fertilizerForm", fertilizerForm);
        model.addAttribute("fertilizerForm", new FertilizerForm());
        return "pages/index";
    }
}