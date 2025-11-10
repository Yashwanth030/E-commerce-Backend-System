package com.incture.ecommerce.dto;

import java.time.LocalDateTime;

public class ApiResponse {
	
	    private Boolean success;
	    private String message;
	    private Object data;
	    private LocalDateTime timestamp = LocalDateTime.now();
	    
		public ApiResponse(Boolean success, String message, Object data, LocalDateTime timestamp) {
			super();
			this.success = success;
			this.message = message;
			this.data = data;
			this.timestamp = timestamp;
		}
	    
	 public Boolean getSuccess() {
		return success;
	}

	public void setSuccess(Boolean success) {
		this.success = success;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}



}
