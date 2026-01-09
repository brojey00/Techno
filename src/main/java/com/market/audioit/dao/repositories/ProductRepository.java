package com.market.audioit.dao.repositories;

import com.market.audioit.dao.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

       // Search by name (case-insensitive)
       List<Product> findByNameContainingIgnoreCase(String name);

       // Filter by category id
       List<Product> findByCategoryId(int categoryId);

       // Filter by max price
       List<Product> findByPriceLessThanEqual(int maxPrice);

       // Combination filters: search by name AND filter by category
       List<Product> findByNameContainingIgnoreCaseAndCategoryId(String name, int categoryId);

       // Combination filters: search by name AND filter by max price
       List<Product> findByNameContainingIgnoreCaseAndPriceLessThanEqual(String name, int maxPrice);

       // Combination filters: filter by category AND max price
       List<Product> findByCategoryIdAndPriceLessThanEqual(int categoryId, int maxPrice);

       // All three filters: search by name AND filter by category AND max price
       @Query("SELECT p FROM Product p WHERE " +
                     "LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')) AND " +
                     "p.category.id = :categoryId AND " +
                     "p.price <= :maxPrice")
       List<Product> findByNameAndCategoryAndPrice(@Param("name") String name,
                     @Param("categoryId") int categoryId,
                     @Param("maxPrice") int maxPrice);
}
