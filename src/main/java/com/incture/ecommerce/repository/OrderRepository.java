package com.incture.ecommerce.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.incture.ecommerce.entity.Order;
import com.incture.ecommerce.entity.User;
import com.incture.ecommerce.enums.OrderStatus;
import com.incture.ecommerce.enums.PaymentStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {
	
    List<Order> findByUser(User user);
 
    Page<Order> findByUserId(Long userId, Pageable pageable);

    List<Order> findByOrderStatus(OrderStatus orderStatus);
    
    Page<Order> findByOrderStatus(OrderStatus orderStatus, Pageable pageable);

    List<Order> findByPaymentStatus(PaymentStatus paymentStatus);
  
    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    List<Order> findOrdersByDateRange(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );

    List<Order> findByUserIdAndOrderStatus(Long userId, OrderStatus orderStatus);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.paymentStatus = 'SUCCESS'")
    Double getTotalRevenue();
    
    // Count orders by status
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderStatus = :status")
    Long countByOrderStatus(@Param("status") OrderStatus status);

}
