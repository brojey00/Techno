package com.market.audioit.service;

import com.market.audioit.dao.entities.Product;
import com.market.audioit.dao.repositories.ProductRepository;
import com.market.audioit.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Product getProductById(int id) {
        return productRepository.findById(id).orElse(null);
    }

    // Search by name
    public List<Product> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    // Filter by category
    public List<Product> filterByCategory(int categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    // Filter by max price
    public List<Product> filterByMaxPrice(int maxPrice) {
        return productRepository.findByPriceLessThanEqual(maxPrice);
    }

    // Search by name and filter by category
    public List<Product> searchAndFilterByCategory(String name, int categoryId) {
        return productRepository.findByNameContainingIgnoreCaseAndCategoryId(name, categoryId);
    }

    // Search by name and filter by max price
    public List<Product> searchAndFilterByPrice(String name, int maxPrice) {
        return productRepository.findByNameContainingIgnoreCaseAndPriceLessThanEqual(name, maxPrice);
    }

    // Filter by category and max price
    public List<Product> filterByCategoryAndPrice(int categoryId, int maxPrice) {
        return productRepository.findByCategoryIdAndPriceLessThanEqual(categoryId, maxPrice);
    }

    // Filter by all three criteria: name, category, and max price
    public List<Product> filterByNameCategoryAndPrice(String name, int categoryId, int maxPrice) {
        return productRepository.findByNameAndCategoryAndPrice(name, categoryId, maxPrice);
    }

    // Create a new product (Admin only)
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    // Update a product (Admin only)
    public Product updateProduct(int id, Product productDetails) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return null;
        }

        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setStock(productDetails.getStock());
        product.setPrice(productDetails.getPrice());
        product.setImage(productDetails.getImage());
        product.setCategory(productDetails.getCategory());

        return productRepository.save(product);
    }

    // Delete a product (Admin only)
    public boolean deleteProduct(int id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
