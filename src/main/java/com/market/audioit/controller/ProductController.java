package com.market.audioit.controller;

import com.market.audioit.dao.entities.Product;
import com.market.audioit.dao.entities.Category;
import com.market.audioit.service.ProductService;
import com.market.audioit.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

/**
 * Product Controller - Spring MVC for Thymeleaf
 * Handles all product-related views and operations
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Value("${app.upload.dir:uploads/products}")
    private String uploadDir;

    /**
     * Display all products with optional filtering
     * GET /products
     */
    @GetMapping
    public String listProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Integer maxPrice,
            Model model) {

        List<Product> products;

        // Handle different filter combinations
        if (name != null && categoryId != null && maxPrice != null) {
            products = productService.filterByNameCategoryAndPrice(name, categoryId, maxPrice);
        } else if (name != null && categoryId != null) {
            products = productService.searchAndFilterByCategory(name, categoryId);
        } else if (name != null && maxPrice != null) {
            products = productService.searchAndFilterByPrice(name, maxPrice);
        } else if (categoryId != null && maxPrice != null) {
            products = productService.filterByCategoryAndPrice(categoryId, maxPrice);
        } else if (name != null) {
            products = productService.searchByName(name);
        } else if (categoryId != null) {
            products = productService.filterByCategory(categoryId);
        } else if (maxPrice != null) {
            products = productService.filterByMaxPrice(maxPrice);
        } else {
            products = productService.getAllProducts();
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("searchName", name);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("maxPrice", maxPrice);

        return "products/list";
    }

    /**
     * Display single product details
     * GET /products/{id}
     */
    @GetMapping("/{id}")
    public String showProduct(@PathVariable int id, Model model) {
        Product product = productService.getProductById(id);

        if (product == null) {
            return "redirect:/products?error=notfound";
        }

        model.addAttribute("product", product);
        return "products/show";
    }

    /**
     * Show form to create a new product (Admin only)
     * GET /products/new
     */
    @GetMapping("/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "products/form";
    }

    /**
     * Show form to edit an existing product (Admin only)
     * GET /products/{id}/edit
     */
    @GetMapping("/{id}/edit")
    public String editProductForm(@PathVariable int id, Model model) {
        Product product = productService.getProductById(id);

        if (product == null) {
            return "redirect:/products?error=notfound";
        }

        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "products/form";
    }

    /**
     * Create a new product (Admin only)
     * POST /products
     */
    @PostMapping
    public String createProduct(
            @ModelAttribute Product product,
            @RequestParam int categoryId,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {

        Category category = categoryService.getCategoryById(categoryId);
        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "Invalid category selected");
            return "redirect:/products/new";
        }

        // Handle file upload
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String imagePath = saveImage(imageFile);
                product.setImage(imagePath);
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("error", "Failed to upload image: " + e.getMessage());
                return "redirect:/products/new";
            }
        } else {
            // Default placeholder image
            product.setImage("/uploads/placeholder.png");
        }

        product.setCategory(category);
        productService.createProduct(product);

        redirectAttributes.addFlashAttribute("success", "Product created successfully!");
        return "redirect:/products";
    }

    /**
     * Update an existing product (Admin only)
     * POST /products/{id}/update
     */
    @PostMapping("/{id}/update")
    public String updateProduct(
            @PathVariable int id,
            @ModelAttribute Product productDetails,
            @RequestParam int categoryId,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes) {

        Category category = categoryService.getCategoryById(categoryId);
        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "Invalid category selected");
            return "redirect:/products/" + id + "/edit";
        }

        // Get existing product to preserve image if no new upload
        Product existingProduct = productService.getProductById(id);
        if (existingProduct == null) {
            redirectAttributes.addFlashAttribute("error", "Product not found");
            return "redirect:/products";
        }

        // Handle file upload
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                String imagePath = saveImage(imageFile);
                productDetails.setImage(imagePath);
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("error", "Failed to upload image: " + e.getMessage());
                return "redirect:/products/" + id + "/edit";
            }
        } else {
            // Keep existing image
            productDetails.setImage(existingProduct.getImage());
        }

        productDetails.setCategory(category);
        Product updatedProduct = productService.updateProduct(id, productDetails);

        if (updatedProduct == null) {
            redirectAttributes.addFlashAttribute("error", "Product not found");
            return "redirect:/products";
        }

        redirectAttributes.addFlashAttribute("success", "Product updated successfully!");
        return "redirect:/products/" + id;
    }

    /**
     * Delete a product (Admin only)
     * POST /products/{id}/delete
     */
    @PostMapping("/{id}/delete")
    public String deleteProduct(
            @PathVariable int id,
            RedirectAttributes redirectAttributes) {

        boolean deleted = productService.deleteProduct(id);

        if (deleted) {
            redirectAttributes.addFlashAttribute("success", "Product deleted successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Product not found");
        }

        return "redirect:/products";
    }

    /**
     * API endpoint for autocomplete search (returns JSON)
     * GET /products/api/search?q=searchTerm
     */
    @GetMapping("/api/search")
    @ResponseBody
    public List<java.util.Map<String, Object>> searchProductsApi(@RequestParam String q) {
        List<Product> products = productService.searchByName(q);

        // Return up to 8 results for autocomplete
        return products.stream()
                .limit(8)
                .map(product -> {
                    java.util.Map<String, Object> item = new java.util.HashMap<>();
                    item.put("id", product.getId());
                    item.put("name", product.getName());
                    item.put("image", product.getImage());
                    item.put("price", product.getPrice());
                    item.put("categoryName", product.getCategory() != null ? product.getCategory().getName() : "");
                    return item;
                })
                .toList();
    }

    /**
     * Search products by category (for AJAX or direct navigation)
     * GET /products/category/{categoryId}
     */
    @GetMapping("/category/{categoryId}")
    public String productsByCategory(@PathVariable int categoryId, Model model) {
        List<Product> products = productService.filterByCategory(categoryId);
        Category category = categoryService.getCategoryById(categoryId);

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("categoryName", category != null ? category.getName() : "Unknown");

        return "products/list";
    }

    /**
     * Helper method to save uploaded image
     */
    private String saveImage(MultipartFile file) throws IOException {
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : ".jpg";
        String newFilename = UUID.randomUUID().toString() + extension;

        // Save file
        Path filePath = uploadPath.resolve(newFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return the web-accessible path
        return "/uploads/" + newFilename;
    }
}
