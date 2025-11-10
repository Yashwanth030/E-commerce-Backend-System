package com.incture.ecommerce.controller;

import com.incture.ecommerce.dto.CartResponse;
import com.incture.ecommerce.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    @Autowired
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add/{userId}/{productId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<CartResponse> addProductToCart(
            @PathVariable Long userId, 
            @PathVariable Long productId, 
            @RequestParam(defaultValue = "1") int quantity) {
        
        CartResponse response = cartService.addProductToCart(userId, productId, quantity);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/update/{userId}/{productId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<CartResponse> updateCartItemQuantity(
            @PathVariable Long userId, 
            @PathVariable Long productId, 
            @RequestParam int quantity) {
        
        CartResponse response = cartService.updateCartItemQuantity(userId, productId, quantity);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/remove/{userId}/{productId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<CartResponse> removeProductFromCart(
            @PathVariable Long userId, 
            @PathVariable Long productId) {
        
        CartResponse response = cartService.removeProductFromCart(userId, productId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<CartResponse> getCart(@PathVariable Long userId) {
        CartResponse response = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(response);
    }
}