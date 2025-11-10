package com.incture.ecommerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.incture.ecommerce.entity.Order;
import com.incture.ecommerce.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
	    List<OrderItem> findByOrder(Order order);
	    List<OrderItem> findByOrderId(Long orderId);	    

	    @Query("SELECT oi.product.id, oi.product.name, SUM(oi.quantity) as totalSold " +
	           "FROM OrderItem oi GROUP BY oi.product.id, oi.product.name " +
	           "ORDER BY totalSold DESC")
	    List<Object[]> findBestSellingProducts();
	    
}
