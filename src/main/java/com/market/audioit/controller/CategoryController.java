package com.market.audioit.controller;

import com.market.audioit.dao.entities.Category;
import com.market.audioit.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Category Controller - Spring MVC for Thymeleaf
 * Handles all category-related views and operations (Admin only)
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * Display all categories
     * GET /categories
     */
    @GetMapping
    public String listCategories(Model model) {
        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);
        return "categories/list";
    }

    /**
     * Display single category with its products
     * GET /categories/{id}
     */
    @GetMapping("/{id}")
    public String showCategory(@PathVariable int id, Model model) {
        Category category = categoryService.getCategoryById(id);

        if (category == null) {
            return "redirect:/categories?error=notfound";
        }

        model.addAttribute("category", category);
        return "categories/show";
    }

    /**
     * Show form to create a new category (Admin only)
     * GET /categories/new
     */
    @GetMapping("/new")
    public String newCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    /**
     * Show form to edit an existing category (Admin only)
     * GET /categories/{id}/edit
     */
    @GetMapping("/{id}/edit")
    public String editCategoryForm(@PathVariable int id, Model model) {
        Category category = categoryService.getCategoryById(id);

        if (category == null) {
            return "redirect:/categories?error=notfound";
        }

        model.addAttribute("category", category);
        return "categories/form";
    }

    /**
     * Create a new category (Admin only)
     * POST /categories
     */
    @PostMapping
    public String createCategory(
            @ModelAttribute Category category,
            RedirectAttributes redirectAttributes) {

        categoryService.createCategory(category);
        redirectAttributes.addFlashAttribute("success", "Category created successfully!");
        return "redirect:/categories";
    }

    /**
     * Update an existing category (Admin only)
     * POST /categories/{id}/update
     */
    @PostMapping("/{id}/update")
    public String updateCategory(
            @PathVariable int id,
            @ModelAttribute Category categoryDetails,
            RedirectAttributes redirectAttributes) {

        Category updatedCategory = categoryService.updateCategory(id, categoryDetails);

        if (updatedCategory == null) {
            redirectAttributes.addFlashAttribute("error", "Category not found");
            return "redirect:/categories";
        }

        redirectAttributes.addFlashAttribute("success", "Category updated successfully!");
        return "redirect:/categories/" + id;
    }

    /**
     * Delete a category (Admin only)
     * POST /categories/{id}/delete
     */
    @PostMapping("/{id}/delete")
    public String deleteCategory(
            @PathVariable int id,
            RedirectAttributes redirectAttributes) {

        boolean deleted = categoryService.deleteCategory(id);

        if (deleted) {
            redirectAttributes.addFlashAttribute("success", "Category deleted successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Category not found or cannot be deleted");
        }

        return "redirect:/categories";
    }
}
