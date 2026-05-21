package com.ecofreshfood.product.service;

import com.ecofreshfood.product.model.entity.Category;
import com.ecofreshfood.product.model.entity.Product;
import com.ecofreshfood.product.repository.CategoryRepository;
import com.ecofreshfood.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;

/**
 * Product management service — the core CRUD maintenance process.
 * Controls the product lifecycle: PENDING_REVIEW → APPROVED → visible to customers.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // ─── CREATE ──────────────────────────────────────────────────────────────
    public Product createProduct(Product product) {
        product.setStatus(Product.ProductStatus.PENDING_REVIEW);
        Product saved = productRepository.save(product);
        log.info("Product created: id={} name='{}' status={}", saved.getId(), saved.getName(), saved.getStatus());
        return saved;
    }

    // ─── READ ─────────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<Product> findAllApprovedProducts() {
        return productRepository.findByStatusOrderByCreatedAtDesc(Product.ProductStatus.APPROVED);
    }

    @Transactional(readOnly = true)
    public List<Product> findAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Product> findByCategory(Long categoryId) {
        return productRepository.findByCategoryIdAndStatus(categoryId, Product.ProductStatus.APPROVED);
    }

    // ─── UPDATE ──────────────────────────────────────────────────────────────
    public Product updateProduct(Long id, Product updates) {
        Product existing = findById(id);
        if (updates.getName() != null)         existing.setName(updates.getName());
        if (updates.getDescription() != null)  existing.setDescription(updates.getDescription());
        if (updates.getPrice() != null)        existing.setPrice(updates.getPrice());
        if (updates.getUnit() != null)         existing.setUnit(updates.getUnit());
        if (updates.getImageUrl() != null)     existing.setImageUrl(updates.getImageUrl());
        if (updates.getOrigin() != null)       existing.setOrigin(updates.getOrigin());
        if (updates.getSupplierName() != null) existing.setSupplierName(updates.getSupplierName());
        if (updates.getHarvestDate() != null)  existing.setHarvestDate(updates.getHarvestDate());
        if (updates.getExpiryDate() != null)   existing.setExpiryDate(updates.getExpiryDate());
        if (updates.getStockQuantity() != null) existing.setStockQuantity(updates.getStockQuantity());

        log.info("Product updated: id={} name='{}'", existing.getId(), existing.getName());
        return productRepository.save(existing);
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────
    public void deleteProduct(Long id) {
        Product product = findById(id);
        productRepository.delete(product);
        log.info("Product deleted: id={} name='{}'", id, product.getName());
    }

    // ─── QUALITY APPROVAL FLOW ───────────────────────────────────────────────
    public Product approveProduct(Long id, Long auditId) {
        Product product = findById(id);
        product.setStatus(Product.ProductStatus.APPROVED);
        product.setQualityAuditId(auditId);
        log.info("Product APPROVED: id={} auditId={}", id, auditId);
        return productRepository.save(product);
    }

    public Product rejectProduct(Long id, Long auditId) {
        Product product = findById(id);
        product.setStatus(Product.ProductStatus.REJECTED);
        product.setQualityAuditId(auditId);
        log.warn("Product REJECTED: id={} auditId={}", id, auditId);
        return productRepository.save(product);
    }

    public void decreaseStock(Long id, int quantity) {
        Product product = findById(id);
        int newStock = product.getStockQuantity() - quantity;
        if (newStock < 0) throw new IllegalStateException("Insufficient stock for product: " + id);
        product.setStockQuantity(newStock);
        if (newStock == 0) product.setStatus(Product.ProductStatus.OUT_OF_STOCK);
        productRepository.save(product);
        log.info("Stock decreased: productId={} quantity={} remaining={}", id, quantity, newStock);
    }
}

