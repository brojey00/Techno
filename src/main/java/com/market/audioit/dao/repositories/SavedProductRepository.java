package com.market.audioit.dao.repositories;

import com.market.audioit.dao.entities.SavedProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedProductRepository extends JpaRepository<SavedProduct, Long> {
    
    // Get all saved products for a specific user
    List<SavedProduct> findByUserId(Long userId);
    
    // Check if a product is already saved by a user
    Optional<SavedProduct> findByUserIdAndProductId(Long userId, int productId);
    
    // Delete a saved product by user and product
    void deleteByUserIdAndProductId(Long userId, int productId);
}
