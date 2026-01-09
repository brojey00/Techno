package com.market.audioit.service;

import com.market.audioit.dao.entities.SavedProduct;
import com.market.audioit.dao.entities.User;
import com.market.audioit.dao.entities.Product;
import com.market.audioit.dao.repositories.SavedProductRepository;
import com.market.audioit.dao.repositories.UserRepository;
import com.market.audioit.dao.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SavedProductService {

    @Autowired
    private SavedProductRepository savedProductRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    // Customer: Check if a product is saved
    public boolean isSaved(Long userId, int productId) {
        return savedProductRepository.findByUserIdAndProductId(userId, productId).isPresent();
    }

    // Customer: Add a product to saved list
    public SavedProduct addToSavedList(Long userId, int productId) {
        User user = userRepository.findById(userId).orElse(null);
        Product product = productRepository.findById(productId).orElse(null);

        if (user == null || product == null) {
            return null;
        }

        // Check if already saved
        Optional<SavedProduct> existingSaved = savedProductRepository.findByUserIdAndProductId(userId, productId);
        if (isSaved(userId, productId)) {
            return existingSaved.get(); // Already saved
        }

        SavedProduct savedProduct = new SavedProduct();
        savedProduct.setUser(user);
        savedProduct.setProduct(product);

        return savedProductRepository.save(savedProduct);
    }

    // Customer: Remove a product from saved list
    public boolean removeFromSavedList(Long userId, int productId) {
        Optional<SavedProduct> savedProduct = savedProductRepository.findByUserIdAndProductId(userId, productId);
        if (savedProduct.isPresent()) {
            savedProductRepository.deleteByUserIdAndProductId(userId, productId);
            return true;
        }
        return false;
    }

    // Customer: Get all saved products for a user
    public List<Product> getSavedProducts(Long userId) {
        List<SavedProduct> savedProducts = savedProductRepository.findByUserId(userId);
        return savedProducts.stream()
                .map(SavedProduct::getProduct)
                .collect(Collectors.toList());
    }

    
    
}
