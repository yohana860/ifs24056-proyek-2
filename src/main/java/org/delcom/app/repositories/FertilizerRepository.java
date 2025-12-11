package org.delcom.app.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.delcom.app.entities.Fertilizer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FertilizerRepository extends JpaRepository<Fertilizer, UUID> {

    // Cari semua fertilizer berdasarkan userId
    List<Fertilizer> findByUserId(UUID userId);

    // Cari fertilizer berdasarkan ID dan userId
    Optional<Fertilizer> findByIdAndUserId(UUID id, UUID userId);

    // Cari fertilizer berdasarkan nama (search) - case insensitive
    @Query("SELECT f FROM Fertilizer f WHERE f.userId = :userId AND " +
           "(LOWER(f.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(f.type) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(f.supplier) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Fertilizer> searchFertilizers(@Param("userId") UUID userId, @Param("search") String search);

    // Hitung total nilai stok
    @Query("SELECT COALESCE(SUM(f.stock * f.price), 0.0) FROM Fertilizer f WHERE f.userId = :userId")
    Double getTotalStockValue(@Param("userId") UUID userId);

    // Hitung total stok
    @Query("SELECT COALESCE(SUM(f.stock), 0) FROM Fertilizer f WHERE f.userId = :userId")
    Long getTotalStock(@Param("userId") UUID userId);

    // Cari fertilizer dengan stok rendah (kurang dari 10)
    @Query("SELECT f FROM Fertilizer f WHERE f.stock < 10 AND f.userId = :userId ORDER BY f.stock ASC")
    List<Fertilizer> findLowStockFertilizers(@Param("userId") UUID userId);

    // ✅ PERBAIKAN: Cari fertilizer yang akan kadaluarsa dalam 30 hari
    // Gunakan parameter date yang sudah dihitung di Java
    @Query("SELECT f FROM Fertilizer f WHERE f.expiryDate <= :expiryDate AND f.userId = :userId ORDER BY f.expiryDate ASC")
    List<Fertilizer> findExpiringSoonFertilizers(@Param("userId") UUID userId, @Param("expiryDate") LocalDate expiryDate);

    // Hapus fertilizer berdasarkan ID dan userId
    void deleteByIdAndUserId(UUID id, UUID userId);
}