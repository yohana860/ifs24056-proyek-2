package org.delcom.app.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;

@Entity
@Table(name = "fertilizers")
public class Fertilizer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false, length = 100)
    private String supplier;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 255)
    private String imagePath;

    // ✅ TAMBAHAN: Kolom minimum_stock dengan default value 10
    @Column(nullable = false)
    private Integer minimumStock = 10;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public Fertilizer() {
    }

    public Fertilizer(UUID userId, String name, String type, Integer stock, Double price,
                     String supplier, LocalDate expiryDate, String description) {
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.stock = stock;
        this.price = price;
        this.supplier = supplier;
        this.expiryDate = expiryDate;
        this.description = description;
        this.minimumStock = 10; // Default value
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Integer getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(Integer minimumStock) {
        this.minimumStock = minimumStock;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Helper method untuk mendapatkan URL gambar
    public String getImageUrl() {
        if (imagePath != null && !imagePath.isEmpty()) {
            return "/fertilizers/image/" + imagePath;
        }
        return null;
    }

    // Helper method untuk cek apakah stok rendah
    public boolean isLowStock() {
        return stock != null && minimumStock != null && stock < minimumStock;
    }

    // Helper method untuk cek apakah akan kadaluarsa
    public boolean isExpiringSoon() {
        if (expiryDate == null) return false;
        LocalDate thirtyDaysFromNow = LocalDate.now().plusDays(30);
        return expiryDate.isBefore(thirtyDaysFromNow) || expiryDate.isEqual(thirtyDaysFromNow);
    }

    // Helper method untuk cek apakah sudah kadaluarsa
    public boolean isExpired() {
        if (expiryDate == null) return false;
        return expiryDate.isBefore(LocalDate.now());
    }

    @Override
    public String toString() {
        return "Fertilizer{" +
                "id=" + id +
                ", userId=" + userId +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", stock=" + stock +
                ", price=" + price +
                ", supplier='" + supplier + '\'' +
                ", expiryDate=" + expiryDate +
                ", minimumStock=" + minimumStock +
                ", imagePath='" + imagePath + '\'' +
                '}';
    }
}