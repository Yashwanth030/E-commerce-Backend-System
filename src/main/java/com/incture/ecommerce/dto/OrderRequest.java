package com.incture.ecommerce.dto;

import com.incture.ecommerce.enums.PaymentMode;

import jakarta.validation.constraints.NotNull;

public class OrderRequest {
	
	@NotNull(message = "Payment mode is required")
    private PaymentMode paymentMode;
    
    private String shippingAddress;
    
    
	public OrderRequest(PaymentMode paymentMode, String shippingAddress) {
		super();
		this.paymentMode = paymentMode;
		this.shippingAddress = shippingAddress;
	}

	public PaymentMode getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(PaymentMode paymentMode) {
		this.paymentMode = paymentMode;
	}

	public String getShippingAddress() {
		return shippingAddress;
	}

	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}


    

}
