package org.delcom.app.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.delcom.app.configs.ApiResponse;
import org.delcom.app.configs.AuthContext;
import org.delcom.app.entities.Fertilizer;
import org.delcom.app.entities.User;
import org.delcom.app.services.FertilizerService;
import org.delcom.app.services.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/fertilizers")
public class FertilizerController {
    private final FertilizerService fertilizerService;
    private final FileStorageService fileStorageService;

    @Autowired
    protected AuthContext authContext;

    public FertilizerController(FertilizerService fertilizerService, FileStorageService fileStorageService) {
        this.fertilizerService = fertilizerService;
        this.fileStorageService = fileStorageService;
    }

    // Menambahkan fertilizer baru dengan gambar
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<ApiResponse<Map<String, UUID>>> createFertilizer(
            @RequestParam("name") String name,
            @RequestParam("type") String type,
            @RequestParam("stock") Integer stock,
            @RequestParam("price") Double price,
            @RequestParam("supplier") String supplier,
            @RequestParam("expiryDate") String expiryDate,
            @RequestParam("description") String description,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {

        // Validasi input
        if (name == null || name.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Nama pupuk tidak valid", null));
        }
        if (type == null || type.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Tipe pupuk tidak valid", null));
        }
        if (stock == null || stock < 0) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Stok tidak valid", null));
        }
        if (price == null || price <= 0) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Harga tidak valid", null));
        }
        if (supplier == null || supplier.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Supplier tidak valid", null));
        }
        if (expiryDate == null || expiryDate.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Tanggal kadaluarsa tidak valid", null));
        }
        if (description == null || description.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Deskripsi tidak valid", null));
        }

        // Validasi autentikasi
        if (!authContext.isAuthenticated()) {
            return ResponseEntity.status(403).body(new ApiResponse<>("fail", "User tidak terautentikasi", null));
        }
        User authUser = authContext.getAuthUser();

        try {
            LocalDate parsedExpiryDate = LocalDate.parse(expiryDate);

            Fertilizer newFertilizer = fertilizerService.createFertilizer(
                    authUser.getId(),
                    name,
                    type,
                    stock,
                    price,
                    supplier,
                    parsedExpiryDate,
                    description
            );

            // Upload gambar jika ada
            if (imageFile != null && !imageFile.isEmpty()) {
                String fileName = fileStorageService.storeFile(imageFile, newFertilizer.getId());
                fertilizerService.updateImage(newFertilizer.getId(), fileName);
            }

            return ResponseEntity.ok(new ApiResponse<>(
                    "success",
                    "Fertilizer berhasil dibuat",
                    Map.of("id", newFertilizer.getId())
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse<>("fail", "Error: " + e.getMessage(), null));
        }
    }

    // Endpoint lainnya tetap sama...
    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllFertilizers(
            @RequestParam(required = false) String search) {
        
        if (!authContext.isAuthenticated()) {
            return ResponseEntity.status(403).body(new ApiResponse<>("fail", "User tidak terautentikasi", null));
        }
        User authUser = authContext.getAuthUser();

        List<Fertilizer> fertilizers = fertilizerService.getAllFertilizers(authUser.getId(), search);
        
        return ResponseEntity.ok(new ApiResponse<>(
                "success",
                "Daftar fertilizer berhasil diambil",
                Map.of("fertilizers", fertilizers)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Fertilizer>>> getFertilizerById(@PathVariable UUID id) {
        
        if (!authContext.isAuthenticated()) {
            return ResponseEntity.status(403).body(new ApiResponse<>("fail", "User tidak terautentikasi", null));
        }
        User authUser = authContext.getAuthUser();

        Fertilizer fertilizer = fertilizerService.getFertilizerById(authUser.getId(), id);
        if (fertilizer == null) {
            return ResponseEntity.status(404).body(new ApiResponse<>("fail", "Fertilizer tidak ditemukan", null));
        }

        return ResponseEntity.ok(new ApiResponse<>(
                "success",
                "Data fertilizer berhasil diambil",
                Map.of("fertilizer", fertilizer)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> updateFertilizer(@PathVariable UUID id, @RequestBody Fertilizer reqFertilizer) {

        if (reqFertilizer.getName() == null || reqFertilizer.getName().isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Nama pupuk tidak valid", null));
        }
        if (reqFertilizer.getType() == null || reqFertilizer.getType().isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Tipe pupuk tidak valid", null));
        }
        if (reqFertilizer.getStock() == null || reqFertilizer.getStock() < 0) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Stok tidak valid", null));
        }
        if (reqFertilizer.getPrice() == null || reqFertilizer.getPrice() <= 0) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Harga tidak valid", null));
        }
        if (reqFertilizer.getSupplier() == null || reqFertilizer.getSupplier().isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Supplier tidak valid", null));
        }
        if (reqFertilizer.getExpiryDate() == null) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Tanggal kadaluarsa tidak valid", null));
        }
        if (reqFertilizer.getDescription() == null || reqFertilizer.getDescription().isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("fail", "Deskripsi tidak valid", null));
        }

        if (!authContext.isAuthenticated()) {
            return ResponseEntity.status(403).body(new ApiResponse<>("fail", "User tidak terautentikasi", null));
        }
        User authUser = authContext.getAuthUser();

        Fertilizer updatedFertilizer = fertilizerService.updateFertilizer(
                authUser.getId(),
                id,
                reqFertilizer.getName(),
                reqFertilizer.getType(),
                reqFertilizer.getStock(),
                reqFertilizer.getPrice(),
                reqFertilizer.getSupplier(),
                reqFertilizer.getExpiryDate(),
                reqFertilizer.getDescription()
        );

        if (updatedFertilizer == null) {
            return ResponseEntity.status(404).body(new ApiResponse<>("fail", "Fertilizer tidak ditemukan", null));
        }

        return ResponseEntity.ok(new ApiResponse<>("success", "Fertilizer berhasil diperbarui", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteFertilizer(@PathVariable UUID id) {
        
        if (!authContext.isAuthenticated()) {
            return ResponseEntity.status(403).body(new ApiResponse<>("fail", "User tidak terautentikasi", null));
        }
        User authUser = authContext.getAuthUser();

        boolean status = fertilizerService.deleteFertilizer(authUser.getId(), id);
        if (!status) {
            return ResponseEntity.status(404).body(new ApiResponse<>("fail", "Fertilizer tidak ditemukan", null));
        }

        return ResponseEntity.ok(new ApiResponse<>("success", "Fertilizer berhasil dihapus", null));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        
        if (!authContext.isAuthenticated()) {
            return ResponseEntity.status(403).body(new ApiResponse<>("fail", "User tidak terautentikasi", null));
        }
        User authUser = authContext.getAuthUser();

        Double totalValue = fertilizerService.getTotalStockValue(authUser.getId());
        Long totalStock = fertilizerService.getTotalStock(authUser.getId());
        List<Fertilizer> lowStock = fertilizerService.getLowStockFertilizers(authUser.getId());
        List<Fertilizer> expiringSoon = fertilizerService.getExpiringSoonFertilizers(authUser.getId());

        return ResponseEntity.ok(new ApiResponse<>(
                "success",
                "Statistik berhasil diambil",
                Map.of(
                        "totalValue", totalValue,
                        "totalStock", totalStock,
                        "lowStockCount", lowStock.size(),
                        "expiringSoonCount", expiringSoon.size()
                )
        ));
    }
}