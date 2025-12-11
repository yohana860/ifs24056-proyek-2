package org.delcom.app.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.delcom.app.entities.Fertilizer;
import org.delcom.app.repositories.FertilizerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FertilizerService {
    
    private final FertilizerRepository fertilizerRepository;
    private final FileStorageService fileStorageService;

    public FertilizerService(FertilizerRepository fertilizerRepository, FileStorageService fileStorageService) {
        this.fertilizerRepository = fertilizerRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public Fertilizer createFertilizer(UUID userId, String name, String type, Integer stock, 
                                      Double price, String supplier, LocalDate expiryDate, 
                                      String description) {
        Fertilizer fertilizer = new Fertilizer(userId, name, type, stock, price, supplier, 
                                              expiryDate, description);
        return fertilizerRepository.save(fertilizer);
    }

    public List<Fertilizer> getAllFertilizers(UUID userId, String search) {
        if (search != null && !search.trim().isEmpty()) {
            return fertilizerRepository.searchFertilizers(userId, search);
        }
        return fertilizerRepository.findByUserId(userId);
    }

    public Fertilizer getFertilizerById(UUID userId, UUID id) {
        return fertilizerRepository.findByIdAndUserId(id, userId).orElse(null);
    }

    @Transactional
    public Fertilizer updateFertilizer(UUID userId, UUID id, String name, String type, 
                                      Integer stock, Double price, String supplier, 
                                      LocalDate expiryDate, String description) {
        Optional<Fertilizer> optionalFertilizer = fertilizerRepository.findByIdAndUserId(id, userId);
        
        if (optionalFertilizer.isPresent()) {
            Fertilizer fertilizer = optionalFertilizer.get();
            fertilizer.setName(name);
            fertilizer.setType(type);
            fertilizer.setStock(stock);
            fertilizer.setPrice(price);
            fertilizer.setSupplier(supplier);
            fertilizer.setExpiryDate(expiryDate);
            fertilizer.setDescription(description);
            return fertilizerRepository.save(fertilizer);
        }
        
        return null;
    }

    @Transactional
    public boolean deleteFertilizer(UUID userId, UUID id) {
        Optional<Fertilizer> optionalFertilizer = fertilizerRepository.findByIdAndUserId(id, userId);
        
        if (optionalFertilizer.isEmpty()) {
            return false;
        }

        Fertilizer fertilizer = optionalFertilizer.get();
        
        // Hapus gambar jika ada
        if (fertilizer.getImagePath() != null && !fertilizer.getImagePath().isEmpty()) {
            try {
                fileStorageService.deleteFile(fertilizer.getImagePath());
            } catch (Exception e) {
                // Log error but continue with deletion
                System.err.println("Failed to delete image: " + e.getMessage());
            }
        }

        fertilizerRepository.delete(fertilizer);
        return true;
    }

    @Transactional
    public Fertilizer updateImage(UUID fertilizerId, String imageFilename) {
        Optional<Fertilizer> optionalFertilizer = fertilizerRepository.findById(fertilizerId);
        
        if (optionalFertilizer.isPresent()) {
            Fertilizer fertilizer = optionalFertilizer.get();

            // Hapus file gambar lama jika ada
            if (fertilizer.getImagePath() != null && !fertilizer.getImagePath().isEmpty()) {
                try {
                    fileStorageService.deleteFile(fertilizer.getImagePath());
                } catch (Exception e) {
                    System.err.println("Failed to delete old image: " + e.getMessage());
                }
            }

            fertilizer.setImagePath(imageFilename);
            return fertilizerRepository.save(fertilizer);
        }
        
        return null;
    }

    // Statistics methods
    public List<Fertilizer> getFertilizersByType(UUID userId, String type) {
        return fertilizerRepository.searchFertilizers(userId, type);
    }

    public List<Fertilizer> getLowStockFertilizers(UUID userId) {
        return fertilizerRepository.findLowStockFertilizers(userId);
    }

    public List<Fertilizer> getExpiringSoonFertilizers(UUID userId) {
        LocalDate thirtyDaysFromNow = LocalDate.now().plusDays(30);
        return fertilizerRepository.findExpiringSoonFertilizers(userId, thirtyDaysFromNow);
    }

    public Double getTotalStockValue(UUID userId) {
        Double value = fertilizerRepository.getTotalStockValue(userId);
        return value != null ? value : 0.0;
    }

    public Long getTotalStock(UUID userId) {
        Long stock = fertilizerRepository.getTotalStock(userId);
        return stock != null ? stock : 0L;
    }
}