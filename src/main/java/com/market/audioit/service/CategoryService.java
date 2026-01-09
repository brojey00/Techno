package com.market.audioit.service;

import com.market.audioit.dao.entities.Category;
import com.market.audioit.dao.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    // Get all categories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Get category by ID
    public Category getCategoryById(int id) {
        return categoryRepository.findById(id).orElse(null);
    }

    // Create a new category (Admin only)
    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    // Update a category (Admin only)
    public Category updateCategory(int id, Category categoryDetails) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            return null;
        }
        
        category.setName(categoryDetails.getName());
        return categoryRepository.save(category);
    }

    // Delete a category (Admin only)
    public boolean deleteCategory(int id) {
        if (categoryRepository.existsById(id)) {
            categoryRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
