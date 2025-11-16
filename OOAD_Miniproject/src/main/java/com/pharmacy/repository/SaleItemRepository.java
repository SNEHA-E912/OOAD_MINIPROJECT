package com.pharmacy.repository;

import com.pharmacy.model.SaleItem;
import com.pharmacy.model.Medicine;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {

    // Best-selling (by quantity sold)
    @Query("SELECT si.medicine FROM SaleItem si GROUP BY si.medicine ORDER BY SUM(si.quantity) DESC")
    List<Medicine> findBestSellingMedicines();

    // Least-selling
    @Query("SELECT si.medicine FROM SaleItem si GROUP BY si.medicine ORDER BY SUM(si.quantity) ASC")
    List<Medicine> findLeastSellingMedicines();

    // Weekly sales (last 7 days)
    @Query("SELECT si FROM SaleItem si WHERE si.sale.saleDate >= :startDate AND si.sale.saleDate <= :endDate")
    List<SaleItem> findSalesBetween(@Param("startDate") LocalDateTime start, @Param("endDate") LocalDateTime end);
}
