package com.ecofreshfood.product.controller;

import com.ecofreshfood.product.model.entity.Product;
import com.ecofreshfood.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product catalog management")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "Get all approved products (Customer view)")
    public ResponseEntity<List<Product>> findApproved() {
        return ResponseEntity.ok(productService.findAllApprovedProducts());
    }

    @GetMapping("/all")
    @Operation(summary = "Get all products regardless of status (Admin/Inspector)")
    public ResponseEntity<List<Product>> findAll() {
        return ResponseEntity.ok(productService.findAllProducts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<Product> findById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get products by category")
    public ResponseEntity<List<Product>> findByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(productService.findByCategory(categoryId));
    }

    @PostMapping
    @Operation(summary = "Create new product (Admin/Inspector)")
    public ResponseEntity<Product> create(@RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(product));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product (Admin/Inspector)")
    public ResponseEntity<Product> update(@PathVariable Long id, @RequestBody Product product) {
        return ResponseEntity.ok(productService.updateProduct(id, product));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product (Admin)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/approve")
    @Operation(summary = "Approve product for sale (Inspector)")
    public ResponseEntity<Product> approve(@PathVariable Long id, @RequestParam Long auditId) {
        return ResponseEntity.ok(productService.approveProduct(id, auditId));
    }

    @PatchMapping("/{id}/reject")
    @Operation(summary = "Reject product from sale (Inspector)")
    public ResponseEntity<Product> reject(@PathVariable Long id, @RequestParam Long auditId) {
        return ResponseEntity.ok(productService.rejectProduct(id, auditId));
    }

    @PatchMapping("/{id}/decrease-stock")
    @Operation(summary = "Decrease product stock (called by order-service)")
    public ResponseEntity<Void> decreaseStock(@PathVariable Long id, @RequestParam int quantity) {
        productService.decreaseStock(id, quantity);
        return ResponseEntity.ok().build();
    }
}
