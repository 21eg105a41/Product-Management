package com.product.management.service;

import com.product.management.model.Product;
import com.product.management.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // ---- CRUD ----

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id).map(existing -> {
            existing.setName(updatedProduct.getName());
            existing.setSku(updatedProduct.getSku());
            existing.setCategory(updatedProduct.getCategory());
            existing.setPrice(updatedProduct.getPrice());
            existing.setStock(updatedProduct.getStock());
            existing.setDescription(updatedProduct.getDescription());
            return productRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    // ---- Search & Filter ----

    public List<Product> searchProducts(String keyword, String category) {
        if ((keyword == null || keyword.isBlank()) && (category == null || category.isBlank())) {
            return productRepository.findAll();
        }
        return productRepository.findByCategoryAndKeyword(
                (category == null || category.isBlank()) ? "" : category,
                (keyword  == null || keyword.isBlank())  ? "" : keyword
        );
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public List<Product> getLowStockProducts() {
        return productRepository.findByStockLessThanEqualAndStockGreaterThan(10, 0);
    }

    public List<Product> getOutOfStockProducts() {
        return productRepository.findByStock(0);
    }

    // ---- Dashboard Stats ----

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        long total = productRepository.count();
        Double totalValue = productRepository.getTotalInventoryValue();
        Long lowStock = productRepository.countLowStock();
        Long outOfStock = productRepository.countOutOfStock();

        stats.put("totalProducts", total);
        stats.put("totalValue", totalValue != null ? Math.round(totalValue) : 0);
        stats.put("lowStock", lowStock != null ? lowStock : 0);
        stats.put("outOfStock", outOfStock != null ? outOfStock : 0);

        // Category breakdown
        List<Object[]> categoryCounts = productRepository.countByCategory();
        Map<String, Long> categoryMap = new HashMap<>();
        for (Object[] row : categoryCounts) {
            categoryMap.put((String) row[0], (Long) row[1]);
        }
        stats.put("categoryBreakdown", categoryMap);

        return stats;
    }

    // ---- Validate SKU uniqueness ----

    public boolean isSkuExists(String sku, Long excludeId) {
        Optional<Product> existing = productRepository.findBySku(sku);
        if (existing.isEmpty()) return false;
        if (excludeId != null && existing.get().getId().equals(excludeId)) return false;
        return true;
    }
}
