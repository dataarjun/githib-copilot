package com.example.catalog.repository;

import com.example.catalog.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    @Transactional(readOnly = true)
    Page<Product> findByActiveTrue(Pageable pageable);

    @Transactional(readOnly = true)
    @Query("""
        SELECT p FROM Product p
        WHERE p.active = true
        AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
          OR LOWER(p.sku)  LIKE LOWER(CONCAT('%', :keyword, '%')))
        """)
    Page<Product> search(@Param("keyword") String keyword, Pageable pageable);

    @Transactional(readOnly = true)
    @Query("SELECT COUNT(p) FROM Product p WHERE p.stockQuantity <= :threshold AND p.active = true")
    long countLowStock(@Param("threshold") int threshold);
}
