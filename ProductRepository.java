package com.product.management.repository;

import com.product.management.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find by category
    List<Product> findByCategory(String category);

    // Find by SKU
    Optional<Product> findBySku(String sku);

    // Search by name (case-insensitive)
    List<Product> findByNameContainingIgnoreCase(String name);

    // Search by name or SKU
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.sku)  LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Product> searchByNameOrSku(@Param("keyword") String keyword);

    // Filter by category and search keyword
    @Query("SELECT p FROM Product p WHERE " +
           "(:category IS NULL OR :category = '' OR p.category = :category) AND " +
           "(:keyword  IS NULL OR :keyword  = '' OR " +
           " LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(p.sku)  LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Product> findByCategoryAndKeyword(
            @Param("category") String category,
            @Param("keyword")  String keyword);

    // Low stock products (stock <= 10 and > 0)
    List<Product> findByStockLessThanEqualAndStockGreaterThan(Integer maxStock, Integer minStock);

    // Out of stock products
    List<Product> findByStock(Integer stock);

    // Count by category
    @Query("SELECT p.category, COUNT(p) FROM Product p GROUP BY p.category")
    List<Object[]> countByCategory();

    // Total inventory value
    @Query("SELECT SUM(p.price * p.stock) FROM Product p")
    Double getTotalInventoryValue();

    // Count low stock
    @Query("SELECT COUNT(p) FROM Product p WHERE p.stock > 0 AND p.stock <= 10")
    Long countLowStock();

    // Count out of stock
    @Query("SELECT COUNT(p) FROM Product p WHERE p.stock = 0")
    Long countOutOfStock();
}
