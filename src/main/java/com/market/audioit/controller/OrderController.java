package com.market.audioit.controller;

import com.market.audioit.dao.entities.Order;
import com.market.audioit.dao.entities.OrderStatus;
import com.market.audioit.dao.entities.Product;
import com.market.audioit.service.OrderService;
import com.market.audioit.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Order Controller - Spring MVC for Thymeleaf
 * Handles all order-related views and operations for both customers and admins
 */
@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    // ==================== CUSTOMER ENDPOINTS ====================

    /**
     * Display customer's orders
     * GET /orders/my-orders
     */
    @GetMapping("/my-orders")
    public String myOrders(
            @RequestParam Long userId,
            @RequestParam(required = false) OrderStatus status,
            Model model) {

        List<Order> orders;
        if (status != null) {
            orders = orderService.getCustomerOrdersByStatus(userId, status);
        } else {
            orders = orderService.getCustomerOrders(userId);
        }

        model.addAttribute("orders", orders);
        model.addAttribute("userId", userId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", OrderStatus.values());

        return "orders/my-orders";
    }

    /**
     * Show order creation form
     * GET /orders/new
     */
    @GetMapping("/new")
    public String newOrderForm(
            @RequestParam int productId,
            @RequestParam Long userId,
            Model model) {

        Product product = productService.getProductById(productId);

        if (product == null || product.getStock() <= 0) {
            return "redirect:/products?error=unavailable";
        }

        model.addAttribute("product", product);
        model.addAttribute("userId", userId);
        return "orders/form";
    }

    /**
     * Create a new order (Customer)
     * POST /orders
     */
    @PostMapping
    public String createOrder(
            @RequestParam Long userId,
            @RequestParam int productId,
            @RequestParam int quantity,
            @RequestParam String location,
            @RequestParam String phoneNumber,
            RedirectAttributes redirectAttributes) {

        Order order = orderService.createOrder(userId, productId, quantity, location, phoneNumber);

        if (order == null) {
            redirectAttributes.addFlashAttribute("error",
                    "Order cannot be created. Check product availability and stock.");
            return "redirect:/products/" + productId;
        }

        redirectAttributes.addFlashAttribute("success", "Order placed successfully!");
        return "redirect:/orders/my-orders?userId=" + userId;
    }

    /**
     * Display order details
     * GET /orders/{orderId}
     */
    @GetMapping("/{orderId}")
    public String showOrder(@PathVariable Long orderId, Model model) {
        Order order = orderService.getOrderDetails(orderId);

        if (order == null) {
            return "redirect:/orders?error=notfound";
        }

        model.addAttribute("order", order);
        return "orders/show";
    }

    /**
     * Cancel an order (Customer)
     * POST /orders/{orderId}/cancel
     */
    @PostMapping("/{orderId}/cancel")
    public String cancelOrder(
            @PathVariable Long orderId,
            @RequestParam Long userId,
            RedirectAttributes redirectAttributes) {

        boolean cancelled = orderService.cancelOrder(orderId, userId);

        if (cancelled) {
            redirectAttributes.addFlashAttribute("success", "Order cancelled successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error",
                    "Order cannot be cancelled. It may already be cancelled or completed.");
        }

        return "redirect:/orders/my-orders?userId=" + userId;
    }

    // ==================== ADMIN ENDPOINTS ====================

    /**
     * Display all orders for admin (with optional status filter)
     * GET /orders/admin
     */
    @GetMapping("/admin")
    public String adminOrders(
            @RequestParam(required = false) OrderStatus status,
            Model model) {

        List<Order> orders;
        if (status != null) {
            orders = orderService.getOrdersByStatus(status);
        } else {
            orders = orderService.getPendingOrders();
        }

        model.addAttribute("orders", orders);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", OrderStatus.values());

        return "orders/admin-list";
    }

    /**
     * Display pending orders for admin
     * GET /orders/admin/pending
     */
    @GetMapping("/admin/pending")
    public String pendingOrders(Model model) {
        List<Order> orders = orderService.getPendingOrders();
        model.addAttribute("orders", orders);
        model.addAttribute("selectedStatus", OrderStatus.PENDING);
        model.addAttribute("statuses", OrderStatus.values());

        return "orders/admin-list";
    }

    /**
     * Accept an order (Admin)
     * POST /orders/{orderId}/accept
     */
    @PostMapping("/{orderId}/accept")
    public String acceptOrder(
            @PathVariable Long orderId,
            RedirectAttributes redirectAttributes) {

        Order order = orderService.acceptOrder(orderId);

        if (order != null) {
            redirectAttributes.addFlashAttribute("success", "Order #" + orderId + " accepted successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Order not found");
        }

        return "redirect:/orders/admin/pending";
    }

    /**
     * Show decline form for admin
     * GET /orders/{orderId}/decline
     */
    @GetMapping("/{orderId}/decline")
    public String declineOrderForm(@PathVariable Long orderId, Model model) {
        Order order = orderService.getOrderDetails(orderId);

        if (order == null) {
            return "redirect:/orders/admin?error=notfound";
        }

        model.addAttribute("order", order);
        return "orders/decline-form";
    }

    /**
     * Decline an order with reason (Admin)
     * POST /orders/{orderId}/decline
     */
    @PostMapping("/{orderId}/decline")
    public String declineOrder(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "No reason provided") String reason,
            RedirectAttributes redirectAttributes) {

        Order order = orderService.declineOrder(orderId, reason);

        if (order != null) {
            redirectAttributes.addFlashAttribute("success", "Order #" + orderId + " declined successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Order not found or cannot be declined");
        }

        return "redirect:/orders/admin/pending";
    }
}
