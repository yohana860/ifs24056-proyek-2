package org.delcom.app.views;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

import org.delcom.app.configs.CustomUserDetails;
import org.delcom.app.dto.FertilizerForm;
import org.delcom.app.dto.ImageFertilizerForm;
import org.delcom.app.entities.Fertilizer;
import org.delcom.app.entities.User;
import org.delcom.app.services.FileStorageService;
import org.delcom.app.services.FertilizerService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/fertilizers")
public class FertilizerView {

    private final FertilizerService fertilizerService;
    private final FileStorageService fileStorageService;

    public FertilizerView(FertilizerService fertilizerService, FileStorageService fileStorageService) {
        this.fertilizerService = fertilizerService;
        this.fileStorageService = fileStorageService;
    }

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

    @PostMapping("/add")
    public String postAddFertilizer(
            @Valid @ModelAttribute("fertilizerForm") FertilizerForm fertilizerForm,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {

        User authUser = getAuthenticatedUser();
        if (authUser == null) {
            return "redirect:/auth/logout";
        }

        // Validasi form
        if (fertilizerForm.getName() == null || fertilizerForm.getName().isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Nama pupuk tidak boleh kosong");
            return "redirect:/";
        }

        if (fertilizerForm.getType() == null || fertilizerForm.getType().isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Tipe pupuk tidak boleh kosong");
            return "redirect:/";
        }

        if (fertilizerForm.getStock() == null || fertilizerForm.getStock() < 0) {
            redirectAttributes.addFlashAttribute("error", "Stok tidak valid");
            return "redirect:/";
        }

        if (fertilizerForm.getPrice() == null || fertilizerForm.getPrice() <= 0) {
            redirectAttributes.addFlashAttribute("error", "Harga tidak valid");
            return "redirect:/";
        }

        if (fertilizerForm.getSupplier() == null || fertilizerForm.getSupplier().isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Supplier tidak boleh kosong");
            return "redirect:/";
        }

        if (fertilizerForm.getExpiryDate() == null) {
            redirectAttributes.addFlashAttribute("error", "Tanggal kadaluarsa tidak boleh kosong");
            return "redirect:/";
        }

        if (fertilizerForm.getDescription() == null || fertilizerForm.getDescription().isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Deskripsi tidak boleh kosong");
            return "redirect:/";
        }

        // Validasi gambar jika ada
        if (imageFile != null && !imageFile.isEmpty()) {
            String contentType = imageFile.getContentType();
            if (contentType == null || 
                (!contentType.equals("image/jpeg") && 
                 !contentType.equals("image/jpg") && 
                 !contentType.equals("image/png") && 
                 !contentType.equals("image/gif"))) {
                redirectAttributes.addFlashAttribute("error", "Format gambar tidak valid. Gunakan JPG, PNG, atau GIF");
                return "redirect:/";
            }

            if (imageFile.getSize() > 5 * 1024 * 1024) { // 5MB
                redirectAttributes.addFlashAttribute("error", "Ukuran gambar terlalu besar. Maksimal 5MB");
                return "redirect:/";
            }
        }

        try {
            // Simpan fertilizer
            Fertilizer entity = fertilizerService.createFertilizer(
                    authUser.getId(),
                    fertilizerForm.getName(),
                    fertilizerForm.getType(),
                    fertilizerForm.getStock(),
                    fertilizerForm.getPrice(),
                    fertilizerForm.getSupplier(),
                    fertilizerForm.getExpiryDate(),
                    fertilizerForm.getDescription());

            if (entity == null) {
                redirectAttributes.addFlashAttribute("error", "Gagal menambahkan pupuk");
                return "redirect:/";
            }

            // Upload gambar jika ada
            if (imageFile != null && !imageFile.isEmpty()) {
                try {
                    String fileName = fileStorageService.storeFile(imageFile, entity.getId());
                    fertilizerService.updateImage(entity.getId(), fileName);
                } catch (IOException e) {
                    // Gambar gagal diupload tapi pupuk sudah tersimpan
                    redirectAttributes.addFlashAttribute("warning", "Pupuk berhasil ditambahkan, tapi gagal mengupload gambar: " + e.getMessage());
                    return "redirect:/";
                }
            }

            redirectAttributes.addFlashAttribute("success", "✅ Pupuk berhasil ditambahkan!");
            return "redirect:/";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/";
        }
    }

    @PostMapping("/update")
    public String postUpdateFertilizer(@ModelAttribute FertilizerForm fertilizerForm,
            RedirectAttributes redirectAttributes) {
        
        User authUser = getAuthenticatedUser();
        if (authUser == null) {
            return "redirect:/auth/logout";
        }

        if (fertilizerForm.getId() == null) {
            redirectAttributes.addFlashAttribute("error", "ID fertilizer tidak valid");
            return "redirect:/";
        }

        try {
            Fertilizer updated = fertilizerService.updateFertilizer(
                    authUser.getId(),
                    fertilizerForm.getId(),
                    fertilizerForm.getName(),
                    fertilizerForm.getType(),
                    fertilizerForm.getStock(),
                    fertilizerForm.getPrice(),
                    fertilizerForm.getSupplier(),
                    fertilizerForm.getExpiryDate(),
                    fertilizerForm.getDescription());

            if (updated == null) {
                redirectAttributes.addFlashAttribute("error", "Gagal memperbarui pupuk");
                return "redirect:/";
            }

            redirectAttributes.addFlashAttribute("success", "✅ Pupuk berhasil diperbarui!");
            return "redirect:/";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteFertilizer(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        
        User authUser = getAuthenticatedUser();
        if (authUser == null) {
            return "redirect:/auth/logout";
        }

        try {
            boolean deleted = fertilizerService.deleteFertilizer(authUser.getId(), id);
            if (!deleted) {
                redirectAttributes.addFlashAttribute("error", "Gagal menghapus pupuk");
                return "redirect:/";
            }

            redirectAttributes.addFlashAttribute("success", "✅ Pupuk berhasil dihapus!");
            return "redirect:/";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/{fertilizerId}")
    public String getDetailFertilizer(@PathVariable UUID fertilizerId, Model model) {
        
        User authUser = getAuthenticatedUser();
        if (authUser == null) {
            return "redirect:/auth/logout";
        }
        
        model.addAttribute("auth", authUser);

        Fertilizer fertilizer = fertilizerService.getFertilizerById(authUser.getId(), fertilizerId);
        if (fertilizer == null) {
            return "redirect:/";
        }
        model.addAttribute("fertilizer", fertilizer);

        ImageFertilizerForm imageFertilizerForm = new ImageFertilizerForm();
        imageFertilizerForm.setId(fertilizerId);
        model.addAttribute("imageFertilizerForm", imageFertilizerForm);

        return "pages/fertilizers/detail";
    }

    @PostMapping("/edit-image")
    public String postEditImageFertilizer(@Valid @ModelAttribute("imageFertilizerForm") ImageFertilizerForm imageFertilizerForm,
            RedirectAttributes redirectAttributes) {

        User authUser = getAuthenticatedUser();
        if (authUser == null) {
            return "redirect:/auth/logout";
        }

        if (imageFertilizerForm.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "File gambar tidak boleh kosong");
            return "redirect:/fertilizers/" + imageFertilizerForm.getId();
        }

        Fertilizer fertilizer = fertilizerService.getFertilizerById(authUser.getId(), imageFertilizerForm.getId());
        if (fertilizer == null) {
            redirectAttributes.addFlashAttribute("error", "Fertilizer tidak ditemukan");
            return "redirect:/";
        }

        if (!imageFertilizerForm.isValidImage()) {
            redirectAttributes.addFlashAttribute("error", "Format file tidak didukung. Gunakan JPG, PNG, atau GIF");
            return "redirect:/fertilizers/" + imageFertilizerForm.getId();
        }

        if (!imageFertilizerForm.isSizeValid(5 * 1024 * 1024)) {
            redirectAttributes.addFlashAttribute("error", "Ukuran file terlalu besar. Maksimal 5MB");
            return "redirect:/fertilizers/" + imageFertilizerForm.getId();
        }

        try {
            String fileName = fileStorageService.storeFile(imageFertilizerForm.getImageFile(), imageFertilizerForm.getId());
            fertilizerService.updateImage(imageFertilizerForm.getId(), fileName);

            redirectAttributes.addFlashAttribute("success", "✅ Gambar berhasil diupload!");
            return "redirect:/fertilizers/" + imageFertilizerForm.getId();
            
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Gagal mengupload gambar: " + e.getMessage());
            return "redirect:/fertilizers/" + imageFertilizerForm.getId();
        }
    }

    @GetMapping("/image/{filename:.+}")
    @ResponseBody
    public Resource getImageByFilename(@PathVariable String filename) {
        try {
            Path file = fileStorageService.loadFile(filename);
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
}