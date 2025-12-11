package org.delcom.app.dto;

import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;

public class ImageFertilizerForm {

    @NotNull(message = "ID tidak boleh kosong")
    private UUID id;

    private MultipartFile imageFile;

    // Constructors
    public ImageFertilizerForm() {
    }

    public ImageFertilizerForm(UUID id, MultipartFile imageFile) {
        this.id = id;
        this.imageFile = imageFile;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public MultipartFile getImageFile() {
        return imageFile;
    }

    public void setImageFile(MultipartFile imageFile) {
        this.imageFile = imageFile;
    }

    // Helper methods
    public boolean isEmpty() {
        return imageFile == null || imageFile.isEmpty();
    }

    public boolean isValidImage() {
        if (isEmpty()) {
            return false;
        }

        String contentType = imageFile.getContentType();
        if (contentType == null) {
            return false;
        }

        return contentType.equals("image/jpeg") ||
               contentType.equals("image/jpg") ||
               contentType.equals("image/png") ||
               contentType.equals("image/gif");
    }

    public boolean isSizeValid(long maxSize) {
        if (isEmpty()) {
            return false;
        }
        return imageFile.getSize() <= maxSize;
    }

    @Override
    public String toString() {
        return "ImageFertilizerForm{" +
                "id=" + id +
                ", imageFile=" + (imageFile != null ? imageFile.getOriginalFilename() : "null") +
                '}';
    }
}