package com.product.management.controller;

import com.product.management.model.Product;
import com.product.management.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    // =====================
    // GET all products
    // GET /api/products
    // GET /api/products?keyword=xyz&category=Electronics
    // =====================
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {

        List<Product> products = productService.searchProducts(keyword, category);
        return ResponseEntity.ok(products);
    }

    // =====================
    // GET product by ID
    // GET /api/products/{id}
    // =====================
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        Optional<Product> product = productService.getProductById(id);
        if (product.isPresent()) {
            return ResponseEntity.ok(product.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(errorResponse("Product not found with id: " + id));
    }

    // =====================
    // POST create product
    // POST /api/products
    // =====================
    @PostMapping
    public ResponseEntity<?> createProduct(@Valid @RequestBody Product product) {
        try {
            // Check SKU uniqueness
            if (product.getSku() != null && !product.getSku().isBlank()) {
                if (productService.isSkuExists(product.getSku(), null)) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(errorResponse("SKU '" + product.getSku() + "' already exists"));
                }
            }
            Product saved = productService.saveProduct(product);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Error creating product: " + e.getMessage()));
        }
    }

    // =====================
    // PUT update product
    // PUT /api/products/{id}
    // =====================
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id,
                                           @Valid @RequestBody Product product) {
        try {
            // Check SKU uniqueness (excluding current product)
            if (product.getSku() != null && !product.getSku().isBlank()) {
                if (productService.isSkuExists(product.getSku(), id)) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(errorResponse("SKU '" + product.getSku() + "' already exists"));
                }
            }
            Product updated = productService.updateProduct(id, product);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(errorResponse(e.getMessage()));
        }
    }

    // =====================
    // DELETE product
    // DELETE /api/products/{id}
    // =====================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Product deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(errorResponse(e.getMessage()));
        }
    }

    // =====================
    // GET dashboard stats
    // GET /api/products/stats
    // =====================
    @GetMapping("/stats/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(productService.getDashboardStats());
    }

    // =====================
    // GET low stock
    // GET /api/products/low-stock
    // =====================
    @GetMapping("/filter/low-stock")
    public ResponseEntity<List<Product>> getLowStock() {
        return ResponseEntity.ok(productService.getLowStockProducts());
    }

    // =====================
    // GET out of stock
    // GET /api/products/out-of-stock
    // =====================
    @GetMapping("/filter/out-of-stock")
    public ResponseEntity<List<Product>> getOutOfStock() {
        return ResponseEntity.ok(productService.getOutOfStockProducts());
    }

    // ---- Helper ----
    private Map<String, String> errorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return error;
    }
}
