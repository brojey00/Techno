package com.market.audioit.controller;

import com.market.audioit.service.CategoryService;
import com.market.audioit.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Home Controller - Spring MVC for Thymeleaf
 * Handles main navigation and home page
 */
@Controller
public class HomeController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    /**
     * Display home page
     * GET /
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "index";
    }

    /**
     * Display about page
     * GET /about
     */
    @GetMapping("/about")
    public String about() {
        return "about";
    }

    /**
     * Display contact page
     * GET /contact
     */
    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
}
