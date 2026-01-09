package com.market.audioit.controller;

import com.market.audioit.dao.entities.Product;
import com.market.audioit.service.SavedProductService;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * SavedProduct Controller - Spring MVC for Thymeleaf
 * Handles wishlist/saved products functionality for customers
 */
@Controller
@RequestMapping("/saved-products")
public class SavedProductController {

    @Autowired
    private SavedProductService savedProductService;

    /**
     * Display all saved products for a user (Wishlist)
     * GET /saved-products
     */
    @GetMapping
    public String listSavedProducts(
            @RequestParam Long userId,
            Model model) {

        List<Product> savedProducts = savedProductService.getSavedProducts(userId);
        model.addAttribute("savedProducts", savedProducts);
        model.addAttribute("userId", userId);

        return "saved-products/list";
    }

    /**
     * Add a product to saved list (Wishlist)
     * POST /saved-products/add
     */
    @PostMapping("/add")
    public String addToSavedList(
            @RequestParam Long userId,
            @RequestParam int productId,
            @RequestParam(required = false) String returnUrl,
            RedirectAttributes redirectAttributes) {

        var result = savedProductService.addToSavedList(userId, productId);

        if (result != null) {
            redirectAttributes.addFlashAttribute("success", "Product added to wishlist!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Cannot add product to wishlist. Check if product exists.");
        }

        // Return to the page they came from, or default to product page
        if (returnUrl != null && !returnUrl.isEmpty()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/products/" + productId;
    }

    /**
     * Remove a product from saved list
     * POST /saved-products/remove
     */
    @PostMapping("/remove")
    public String removeFromSavedList(
            @RequestParam Long userId,
            @RequestParam int productId,
            @RequestParam(required = false) String returnUrl,
            RedirectAttributes redirectAttributes) {

        boolean removed = savedProductService.removeFromSavedList(userId, productId);

        if (removed) {
            redirectAttributes.addFlashAttribute("success", "Product removed from wishlist!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Product not found in wishlist");
        }

        // Return to the page they came from, or default to wishlist
        if (returnUrl != null && !returnUrl.isEmpty()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/saved-products?userId=" + userId;
    }

    /**
     * Toggle saved status (add if not saved, remove if saved)
     * POST /saved-products/toggle
     */
    @PostMapping("/toggle")
    public String toggleSavedStatus(
            @RequestParam Long userId,
            @RequestParam int productId,
            @RequestParam(required = false) String returnUrl,
            RedirectAttributes redirectAttributes) {

        boolean isSaved = savedProductService.isSaved(userId, productId);

        if (isSaved) {
            savedProductService.removeFromSavedList(userId, productId);
            redirectAttributes.addFlashAttribute("success", "Product removed from wishlist!");
        } else {
            savedProductService.addToSavedList(userId, productId);
            redirectAttributes.addFlashAttribute("success", "Product added to wishlist!");
        }

        // Return to the page they came from, or default to product page
        if (returnUrl != null && !returnUrl.isEmpty()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/products/" + productId;
    }

    /**
     * Toggle saved status via AJAX (returns JSON)
     * POST /saved-products/toggle-ajax
     */
    @PostMapping("/toggle-ajax")
    @ResponseBody
    public java.util.Map<String, Object> toggleSavedStatusAjax(
            @RequestParam Long userId,
            @RequestParam int productId) {

        boolean isSaved = savedProductService.isSaved(userId, productId);
        java.util.Map<String, Object> response = new java.util.HashMap<>();

        if (isSaved) {
            savedProductService.removeFromSavedList(userId, productId);
            response.put("saved", false);
            response.put("message", "Product removed from wishlist!");
        } else {
            savedProductService.addToSavedList(userId, productId);
            response.put("saved", true);
            response.put("message", "Product added to wishlist!");
        }

        return response;
    }
}
