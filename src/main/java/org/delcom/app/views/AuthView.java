package org.delcom.app.views;

import org.delcom.app.dto.LoginForm;
import org.delcom.app.dto.RegisterForm;
import org.delcom.app.entities.User;
import org.delcom.app.services.UserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/auth")
public class AuthView {

    private final UserService userService;

    public AuthView(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        // Jika sudah login, redirect ke home
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() 
            && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }

        model.addAttribute("loginForm", new LoginForm());
        return "pages/auth/login";
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        // Jika sudah login, redirect ke home
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() 
            && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }

        model.addAttribute("registerForm", new RegisterForm());
        return "pages/auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registerForm") RegisterForm registerForm,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes,
                              Model model) {

        // Validasi form errors
        if (bindingResult.hasErrors()) {
            return "pages/auth/register";
        }

        // Validasi password confirmation
        if (!registerForm.getPassword().equals(registerForm.getConfirmPassword())) {
            model.addAttribute("error", "Password dan konfirmasi password tidak cocok");
            return "pages/auth/register";
        }

        // Cek apakah email sudah terdaftar
        if (userService.isEmailExists(registerForm.getEmail())) {
            model.addAttribute("error", "Email sudah terdaftar");
            return "pages/auth/register";
        }

        try {
            // Register user
            userService.registerUser(
                registerForm.getName(),
                registerForm.getEmail(),
                registerForm.getPassword()
            );

            redirectAttributes.addFlashAttribute("success", "Registrasi berhasil! Silakan login.");
            return "redirect:/auth/login";

        } catch (Exception e) {
            model.addAttribute("error", "Gagal melakukan registrasi: " + e.getMessage());
            return "pages/auth/register";
        }
    }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/auth/login?logout=true";
    }
}