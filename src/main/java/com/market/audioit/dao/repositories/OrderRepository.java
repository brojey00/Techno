package com.market.audioit.dao.repositories;

import com.market.audioit.dao.entities.Order;
import com.market.audioit.dao.entities.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
//import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Get all orders for a specific user
    List<Order> findByUserId(Long userId);
    
    // Get orders by status (for admin to see PENDING, ACCEPTED, DECLINED)
    List<Order> findByStatus(OrderStatus status);
    
    // Get orders for a user with specific status
    List<Order> findByUserIdAndStatus(Long userId, OrderStatus status);
    
    // Get pending orders (for admin to review)
    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);
}
