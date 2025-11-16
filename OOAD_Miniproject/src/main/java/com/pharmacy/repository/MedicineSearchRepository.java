package com.pharmacy.repository;

import com.pharmacy.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicineSearchRepository extends JpaRepository<Medicine, Long> {
    
    @Query("SELECT m FROM Medicine m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Medicine> searchByName(@Param("query") String query);
    
    @Query("SELECT m FROM Medicine m WHERE LOWER(m.category) = LOWER(:category)")
    List<Medicine> findByCategory(@Param("category") String category);
    
    @Query("SELECT DISTINCT m.category FROM Medicine m")
    List<String> findAllCategories();
    
    @Query("SELECT m FROM Medicine m WHERE m.quantity > 0")
    List<Medicine> findAllInStock();
    
    @Query(value = """
        SELECT * FROM medicine m 
        WHERE m.quantity > 0 
        AND m.id != :excludeId
        AND (
            (m.category = :category)
            OR (m.composition LIKE %:keyword%)
            OR (m.therapeutic_effects LIKE %:keyword%)
        )
        ORDER BY 
            CASE 
                WHEN m.category = :category AND m.composition LIKE %:keyword% THEN 1
                WHEN m.category = :category THEN 2
                WHEN m.composition LIKE %:keyword% THEN 3
                ELSE 4
            END
        LIMIT 5
        """, nativeQuery = true)
    List<Medicine> findBestAlternatives(
        @Param("keyword") String keyword,
        @Param("category") String category,
        @Param("excludeId") Long excludeId);
}