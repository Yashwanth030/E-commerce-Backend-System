package com.incture.ecommerce.exception;

public class InsufficientStockException extends RuntimeException {
	public InsufficientStockException(String message) {
		super(message);
	}
	
	public InsufficientStockException(String productName, Integer availableStock) {
        super(String.format("Insufficient stock for product '%s'. Available: %d", 
            productName, availableStock));
    }

}
