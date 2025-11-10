package com.incture.ecommerce.service;

import com.incture.ecommerce.dto.OrderItemResponse;
import com.incture.ecommerce.dto.OrderResponse;
import com.incture.ecommerce.entity.*;
import com.incture.ecommerce.enums.OrderStatus;
import com.incture.ecommerce.enums.PaymentStatus;
import com.incture.ecommerce.dto.OrderRequest;
import com.incture.ecommerce.exception.ResourceNotFoundException;
import com.incture.ecommerce.exception.BadRequestException;
import com.incture.ecommerce.exception.InsufficientStockException;
import com.incture.ecommerce.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository; 

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        CartRepository cartRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository,
                        CartItemRepository cartItemRepository) { 
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository; 
    }

    public OrderResponse createOrder(Long userId, OrderRequest orderRequest) {
        logger.info("Creating order for user {}", userId);

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart", "user id", userId));

        List<CartItem> cartItems = cart.getCartItems();
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cannot checkout empty cart.");
        }

        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException(product.getName(), product.getStock());
            }
        }

        PaymentStatus paymentStatus = simulatePayment(cart.getTotalPrice());

        Order order = new Order(null, user, cart.getTotalPrice(), orderRequest.getPaymentMode(), 
                                paymentStatus, OrderStatus.PLACED);

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();

            OrderItem orderItem = new OrderItem(null, order, product, cartItem.getQuantity(), product.getPrice());
            order.getOrderItems().add(orderItem);

            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);
        }

        Order savedOrder = orderRepository.save(order);

        cartItemRepository.deleteByCart(cart);
        cart.setTotalPrice(0.0);
        cartRepository.save(cart);

        logger.info("Order created successfully with ID: {}", savedOrder.getId());
        return mapToOrderResponse(savedOrder);
    }

    private PaymentStatus simulatePayment(Double amount) {
        return new Random().nextInt(100) < 80 ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        logger.info("Fetching orders for user {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        return orderRepository.findByUser(user).stream()
            .map(this::mapToOrderResponse)
            .collect(Collectors.toList());
    }

    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
        logger.info("Updating order {} status to {}", orderId, newStatus);
        
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        
        order.setOrderStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);
        
        logger.info("Order status updated successfully");
        return mapToOrderResponse(updatedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        logger.info("Fetching order {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        
        return mapToOrderResponse(order);
    }
    
    private OrderResponse mapToOrderResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUser().getId());
        response.setUserName(order.getUser().getName());
        response.setTotalAmount(order.getTotalAmount());
        response.setPaymentMode(order.getPaymentMode());
        response.setPaymentStatus(order.getPaymentStatus());
        response.setOrderStatus(order.getOrderStatus());
        response.setOrderDate(order.getOrderDate());
        response.setTotalItems(order.getOrderItems().size());
        
        response.setItems(order.getOrderItems().stream()
            .map(this::mapToOrderItemResponse)
            .collect(Collectors.toList()));
        
        return response;
    }
    
    private OrderItemResponse mapToOrderItemResponse(OrderItem item) {
        return new OrderItemResponse(
            item.getId(),
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getProduct().getImageUrl(),
            item.getQuantity(),
            item.getPrice(),
            item.getSubtotal()
        );
    }
}