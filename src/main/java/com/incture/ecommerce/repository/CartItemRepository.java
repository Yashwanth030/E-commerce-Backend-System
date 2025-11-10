package com.incture.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.incture.ecommerce.entity.Cart;
import com.incture.ecommerce.entity.CartItem;
import com.incture.ecommerce.entity.Product;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);    
    List<CartItem> findByCart(Cart cart);    
    void deleteByCart(Cart cart);
    boolean existsByCartAndProduct(Cart cart, Product product);
}
