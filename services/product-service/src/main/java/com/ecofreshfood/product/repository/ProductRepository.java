package com.ecofreshfood.product.repository;

import com.ecofreshfood.product.model.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByStatusOrderByCreatedAtDesc(Product.ProductStatus status);

    List<Product> findByCategoryIdAndStatus(Long categoryId, Product.ProductStatus status);

    // Use derived query instead of @Query to avoid JPQL enum literal issues
    List<Product> findByExpiryDateLessThanEqualAndStatus(LocalDate date, Product.ProductStatus status);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.status = :status")
    long countByStatus(Product.ProductStatus status);
}

