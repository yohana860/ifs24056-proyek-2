package org.delcom.app.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ImageFertilizerFormTest {

    // --- 1. Test Constructor, Getters, dan Setters ---
    @Test
    @DisplayName("Test Constructor dan Getters Setters")
    void testConstructorsAndAccessors() {
        // Test Parameterized Constructor
        UUID id = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "content".getBytes());
        
        ImageFertilizerForm form = new ImageFertilizerForm(id, file);
        
        assertEquals(id, form.getId());
        assertEquals(file, form.getImageFile());

        // Test Default Constructor & Setters
        ImageFertilizerForm form2 = new ImageFertilizerForm();
        form2.setId(id);
        form2.setImageFile(file);

        assertEquals(id, form2.getId());
        assertEquals(file, form2.getImageFile());
    }

    // --- 2. Test isEmpty() ---
    @Test
    @DisplayName("isEmpty: Harus true jika null atau kosong, false jika ada isi")
    void testIsEmpty() {
        ImageFertilizerForm form = new ImageFertilizerForm();

        // Case 1: imageFile is NULL
        form.setImageFile(null);
        assertTrue(form.isEmpty(), "Harus true karena file null");

        // Case 2: imageFile is EMPTY (byte length 0)
        MockMultipartFile emptyFile = new MockMultipartFile("file", new byte[0]);
        form.setImageFile(emptyFile);
        assertTrue(form.isEmpty(), "Harus true karena file kosong");

        // Case 3: imageFile has CONTENT
        MockMultipartFile validFile = new MockMultipartFile("file", "content".getBytes());
        form.setImageFile(validFile);
        assertFalse(form.isEmpty(), "Harus false karena file ada isinya");
    }

    // --- 3. Test isValidImage() ---
    @Test
    @DisplayName("isValidImage: Cek validasi content type")
    void testIsValidImage() {
        ImageFertilizerForm form = new ImageFertilizerForm();

        // Case 1: File Empty/Null -> False (Masuk blok if(isEmpty()))
        form.setImageFile(null);
        assertFalse(form.isValidImage());

        // Case 2: Content Type NULL -> False
        MockMultipartFile nullTypeFile = new MockMultipartFile("file", "test.jpg", null, "content".getBytes());
        form.setImageFile(nullTypeFile);
        assertFalse(form.isValidImage(), "Harus false jika content type null");

        // Case 3: Valid Image Types (JPEG, JPG, PNG, GIF) -> True
        String[] validTypes = {"image/jpeg", "image/jpg", "image/png", "image/gif"};
        for (String type : validTypes) {
            MockMultipartFile validFile = new MockMultipartFile("file", "test", type, "content".getBytes());
            form.setImageFile(validFile);
            assertTrue(form.isValidImage(), "Harus true untuk tipe: " + type);
        }

        // Case 4: Invalid Type (misal PDF) -> False
        MockMultipartFile invalidFile = new MockMultipartFile("file", "doc.pdf", "application/pdf", "content".getBytes());
        form.setImageFile(invalidFile);
        assertFalse(form.isValidImage(), "Harus false untuk tipe selain image");
    }

    // --- 4. Test isSizeValid() ---
    @Test
    @DisplayName("isSizeValid: Cek validasi ukuran file")
    void testIsSizeValid() {
        ImageFertilizerForm form = new ImageFertilizerForm();
        long maxSize = 100; // 100 bytes

        // Case 1: File Empty -> False
        form.setImageFile(null);
        assertFalse(form.isSizeValid(maxSize));

        // Case 2: Size Valid (Under limit)
        // File ukuran 10 bytes, Limit 100 bytes -> True
        MockMultipartFile smallFile = new MockMultipartFile("file", "small", "text/plain", new byte[10]);
        form.setImageFile(smallFile);
        assertTrue(form.isSizeValid(maxSize));

        // Case 3: Size Invalid (Over limit)
        // File ukuran 10 bytes, Limit 5 bytes -> False
        assertFalse(form.isSizeValid(5));
    }

    // --- 5. Test toString() ---
    @Test
    @DisplayName("toString: Harus menangani null check pada nama file")
    void testToString() {
        ImageFertilizerForm form = new ImageFertilizerForm();
        UUID id = UUID.randomUUID();
        form.setId(id);

        // Case 1: imageFile is NULL
        // toString akan mencetak "null" di bagian imageFile
        String resultNull = form.toString();
        assertTrue(resultNull.contains(id.toString()));
        assertTrue(resultNull.contains("imageFile=null"));

        // Case 2: imageFile NOT NULL
        // toString akan mencetak nama file aslinya
        MockMultipartFile file = new MockMultipartFile("file", "my-photo.png", "image/png", "x".getBytes());
        form.setImageFile(file);
        
        String resultNotNull = form.toString();
        assertTrue(resultNotNull.contains("my-photo.png"));
    }
}