package com.incture.ecommerce.service;

import com.incture.ecommerce.dto.CartItemResponse;
import com.incture.ecommerce.dto.CartResponse;
import com.incture.ecommerce.entity.*;
import com.incture.ecommerce.exception.BadRequestException;
import com.incture.ecommerce.exception.InsufficientStockException;
import com.incture.ecommerce.exception.ResourceNotFoundException;
import com.incture.ecommerce.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartService {

    private static final Logger logger = LoggerFactory.getLogger(CartService.class);

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Autowired
    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository, 
                       ProductRepository productRepository, UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
            .orElseGet(() -> {
                User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
                Cart newCart = new Cart(null, user, 0.0, null, null, null); 
                return cartRepository.save(newCart);
            });
    }

    public CartResponse addProductToCart(Long userId, Long productId, int quantity) {
        logger.info("Adding product {} to cart for user {}", productId, userId);
        
        if (quantity <= 0) {
            throw new BadRequestException("Quantity must be positive.");
        }
        
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        
        if (product.getStock() < quantity) {
            throw new InsufficientStockException("Product", product.getStock());
        }

        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)
            .orElseGet(() -> new CartItem(null, cart, product, 0)); 
        
        cartItem.setQuantity(cartItem.getQuantity() + quantity);
        cartItemRepository.save(cartItem);

        cart.calculateTotalPrice();
        Cart updatedCart = cartRepository.save(cart);
        
        logger.info("Product added to cart successfully");
        return mapToCartResponse(updatedCart);
    }

    public CartResponse updateCartItemQuantity(Long userId, Long productId, int newQuantity) {
        logger.info("Updating cart item quantity for user {}", userId);
        
        if (newQuantity <= 0) {
            return removeProductFromCart(userId, productId);
        }
        
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart", "user id", userId));
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)
            .orElseThrow(() -> new ResourceNotFoundException("CartItem", "product id", productId));
        
        if (product.getStock() < newQuantity) {
            throw new InsufficientStockException("Product", product.getStock());
        }
        
        cartItem.setQuantity(newQuantity);
        cartItemRepository.save(cartItem);

        cart.calculateTotalPrice();
        Cart updatedCart = cartRepository.save(cart);
        
        logger.info("Cart item quantity updated successfully");
        return mapToCartResponse(updatedCart);
    }

    public CartResponse removeProductFromCart(Long userId, Long productId) {
        logger.info("Removing product {} from cart for user {}", productId, userId);
        
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart", "user id", userId));
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)
            .orElseThrow(() -> new ResourceNotFoundException("CartItem", "product id", productId));
        
        cartItemRepository.delete(cartItem);
        
        cart.getCartItems().remove(cartItem); 
        cart.calculateTotalPrice(); 
        Cart updatedCart = cartRepository.save(cart);
        
        logger.info("Product removed from cart successfully");
        return mapToCartResponse(updatedCart);
    }
    
    @Transactional(readOnly = true)
    public CartResponse getCartByUserId(Long userId) {
        logger.info("Fetching cart for user {}", userId);
        
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart", "user id", userId));
        
        return mapToCartResponse(cart);
    }
    
    private CartResponse mapToCartResponse(Cart cart) {
        CartResponse response = new CartResponse();
        response.setId(cart.getId());
        response.setUserId(cart.getUser().getId());
        response.setTotalPrice(cart.getTotalPrice());
        response.setTotalItems(cart.getCartItems().size());
        
        response.setItems(cart.getCartItems().stream()
            .map(this::mapToCartItemResponse)
            .collect(Collectors.toList()));
        
        return response;
    }
    
    private CartItemResponse mapToCartItemResponse(CartItem item) {
        return new CartItemResponse(
            item.getId(),
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getProduct().getPrice(),
            item.getProduct().getImageUrl(),
            item.getQuantity(),
            item.getSubtotal()
        );
    }
}