package com.market.audioit.service;

import com.market.audioit.dao.entities.*;
import com.market.audioit.dao.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    // Customer: Create a new order (for one product)
    // Stock is NOT reduced here - only when admin accepts the order
    public Order createOrder(Long userId, int productId, int quantity, String location, String phoneNumber) {
        User user = userRepository.findById(userId).orElse(null);
        Product product = productRepository.findById(productId).orElse(null);

        if (user == null || product == null) {
            return null;
        }

        // Check stock availability
        if (product.getStock() < quantity) {
            return null; // Not enough stock
        }

        Order order = new Order();
        order.setUser(user);
        order.setProduct(product);
        order.setQuantity(quantity);
        order.setLocation(location);
        order.setPhoneNumber(phoneNumber);
        order.setStatus(OrderStatus.PENDING);

        // Stock is NOT reduced when order is created
        // It will be reduced when admin accepts the order

        return orderRepository.save(order);
    }

    // Customer: Cancel an order (only if PENDING)
    public boolean cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null || !order.getUser().getId().equals(userId)) {
            return false;
        }

        // Can only cancel pending orders
        if (order.getStatus() != OrderStatus.PENDING) {
            return false;
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        return true;
    }

    // Customer: Get their orders
    public List<Order> getCustomerOrders(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    // Admin: Get all pending orders
    public List<Order> getPendingOrders() {
        return orderRepository.findByStatusOrderByCreatedAtDesc(OrderStatus.PENDING);
    }

    // Admin: Accept an order - THIS IS WHERE STOCK IS REDUCED
    public Order acceptOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return null;
        }

        // Only accept pending orders
        if (order.getStatus() != OrderStatus.PENDING) {
            return null;
        }

        // Check if there's still enough stock
        Product product = order.getProduct();
        if (product.getStock() < order.getQuantity()) {
            return null; // Not enough stock anymore
        }

        // Reduce stock when order is accepted
        product.setStock(product.getStock() - order.getQuantity());
        productRepository.save(product);

        order.setStatus(OrderStatus.ACCEPTED);
        return orderRepository.save(order);
    }

    // Admin: Decline an order - Stock is NOT affected since it wasn't reduced
    public Order declineOrder(Long orderId, String reason) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return null;
        }

        // Only decline pending orders
        if (order.getStatus() != OrderStatus.PENDING) {
            return null;
        }

        // Stock is NOT restored since it was never reduced
        order.setStatus(OrderStatus.CANCELLED);
        order.setAdminComment(reason);
        return orderRepository.save(order);
    }

    // Get order details
    public Order getOrderDetails(Long orderId) {
        return orderRepository.findById(orderId).orElse(null);
    }

    // Get all orders by status
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    // Get customer orders by status
    public List<Order> getCustomerOrdersByStatus(Long userId, OrderStatus status) {
        return orderRepository.findByUserIdAndStatus(userId, status);
    }
}
