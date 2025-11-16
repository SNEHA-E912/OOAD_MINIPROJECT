package com.pharmacy.repository;

import com.pharmacy.model.Medicine;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
// public interface SupplierRepository extends JpaRepository<Supplier, Long> {}
// public interface SaleRepository extends JpaRepository<Sale, Long> {}
// public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {}

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

        // Existing methods
        List<Medicine> findByQuantityLessThan(int threshold);

        List<Medicine> findByExpiryDateBetween(Date startDate, Date endDate);

        List<Medicine> findByExpiryDateBefore(Date date);

        // New category methods
        @Query("SELECT DISTINCT m.category FROM Medicine m")
        List<String> findDistinctCategories();

        @Query("SELECT m FROM Medicine m WHERE m.category = :category")
        List<Medicine> findByCategory(String category);

        // Case-insensitive search
        @Query("SELECT m FROM Medicine m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%'))")
        List<Medicine> findByNameContainingIgnoreCase(String name);

        @Query("SELECT m FROM Medicine m WHERE " +
                        "m.quantity < :lowStockThreshold OR " +
                        "(m.expiryDate BETWEEN CURRENT_DATE AND :warningDate)")
        List<Medicine> findAllAlertItems(int lowStockThreshold, Date warningDate);

        @Query("SELECT m FROM Medicine m WHERE m.expiryDate BETWEEN :startDate AND :endDate ORDER BY m.expiryDate ASC")
        List<Medicine> findExpiringBetweenDates(@Param("startDate") Date startDate,
                        @Param("endDate") Date endDate);

        @Query("SELECT m FROM Medicine m WHERE m.quantity > 0")
        List<Medicine> findByQuantityGreaterThan(int quantity);
}