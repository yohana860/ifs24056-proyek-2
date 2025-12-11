package org.delcom.app.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.*;

public class FertilizerForm {

    private UUID id;

    @NotBlank(message = "Nama pupuk tidak boleh kosong")
    @Size(max = 100, message = "Nama pupuk maksimal 100 karakter")
    private String name;

    @NotBlank(message = "Tipe pupuk tidak boleh kosong")
    @Size(max = 50, message = "Tipe pupuk maksimal 50 karakter")
    private String type;

    @NotNull(message = "Stok tidak boleh kosong")
    @Min(value = 0, message = "Stok tidak boleh negatif")
    private Integer stock;

    @NotNull(message = "Harga tidak boleh kosong")
    @DecimalMin(value = "0.01", message = "Harga harus lebih dari 0")
    private Double price;

    @NotBlank(message = "Supplier tidak boleh kosong")
    @Size(max = 100, message = "Supplier maksimal 100 karakter")
    private String supplier;

    @NotNull(message = "Tanggal kadaluarsa tidak boleh kosong")
    private LocalDate expiryDate;

    @NotBlank(message = "Deskripsi tidak boleh kosong")
    private String description;

    // Untuk konfirmasi delete
    private String confirmName;

    // Constructors
    public FertilizerForm() {
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public String getConfirmName() {
        return confirmName;
    }

    public void setConfirmName(String confirmName) {
        this.confirmName = confirmName;
    }

    @Override
    public String toString() {
        return "FertilizerForm{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", stock=" + stock +
                ", price=" + price +
                ", supplier='" + supplier + '\'' +
                ", expiryDate=" + expiryDate +
                '}';
    }
}