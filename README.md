## E-Commerce Backend System
### Project Overview

This project is a RESTful backend service developed using Spring Boot. 
It provides core functionalities for an online shopping platform, including user management, product catalog, cart operations, order management, and payment simulation.
The system ensures data security, scalability, and maintainability through the use of layered architecture, Spring Security, and MySQL as the database.

Key Features

User registration, login, and profile management
Product catalog with CRUD operations
Cart functionality with item addition, removal, and quantity updates
Order placement and management
Payment simulation for order confirmation
Role-based access control (Admin and Customer) using JWT
Password encryption using BCrypt
Centralized exception handling

Technologies Used

Java
Spring Boot
Spring Data JPA
Spring Security (JWT Authentication)
MySQL Database
Maven
Postman (for API testing)

Project Structure

Controller Layer – Handles incoming API requests and sends responses
Service Layer – Contains business logic and validation
Repository Layer – Manages data persistence using JPA repositories
Entity Layer – Represents database entities
Security Layer – Handles authentication and authorization through JWT

com.incture.ecommerce.controller

com.incture.ecommerce.service

com.incture.ecommerce.repository

com.incture.ecommerce.entity

com.incture.ecommerce.dto

com.incture.ecommerce.exception

com.incture.ecommerce.config

com.incture.ecommerce.enums

com.incture.ecommerce.security

Setup Instructions

1. Prerequisites

Java 17 or later
MySQL 8.0 or higher
Maven

2. Database Configuration in MySQL

Create a database:
CREATE DATABASE ecommerceDB;

src/main/resources/application.properties:

server.port=8082

spring.datasource.url=jdbc:mysql://localhost:3306/ecommerceDB

spring.datasource.username=root

spring.datasource.password=Yashu@003

spring.jpa.hibernate.ddl-auto=update

spring.jpa.show-sql=true

jwt.secret=YOUR_SECRET_KEY

jwt.expiration=86400000

3. Run as Spring Boot App

Application URL: http://localhost:8082

4. Creating an Admin Account

USE ecommerceDB;
INSERT INTO users (name, email, password, role, is_active, created_at, updated_at)
VALUES ('Admin', 'admin@ecommerce.com',
        '$2a$10$3PY8YF.qDXBLQQlSYTsxD.5jGgxq8Z9nQ3H5xB3SJZGLxYvWqKp0e',
        'ADMIN', true, NOW(), NOW());


Admin Credentials:
Email: admin@ecommerce.com
Password: admin123

Entity Overview

User – id, name, email, password, role, is_active. Relations: One-to-One with Cart, One-to-Many with Orders
Product – id, name, description, price, stock, category. Relations: Referenced in CartItem and OrderItem
Cart – id, user_id, total_price. Relations: One-to-Many with CartItem
CartItem – id, product_id, cart_id, quantity. Relations: Many-to-One with Cart and Product
Order – id, user_id, total_amount, status, created_at. Relations: One-to-Many with OrderItem
OrderItem – id, order_id, product_id, price, quantity. Relations: Many-to-One with Order and Product

API Endpoints

All endpoints start with /api. 
For protected routes, include a valid JWT token:
Authorization: Bearer <JWT_TOKEN>

User APIs
POST /api/users/register – Register a new user
POST /api/users/login – Authenticate user and return JWT
GET /api/users/{id} – Get user profile
PUT /api/users/{id} – Update user profile
PUT /api/users/{id}/password – Change password
DELETE /api/users/{id} – Delete user (Admin only)

Product APIs
POST /api/products – Add new product (Admin)
GET /api/products – List all products
GET /api/products/{id} – Get product details
PUT /api/products/{id} – Update product (Admin)
DELETE /api/products/{id} – Delete product (Admin)

Cart APIs

POST /api/cart/add/{userId}/{productId}?quantity=1 – Add item to cart
PUT /api/cart/update/{userId}/{productId}?quantity=2 – Update item quantity
DELETE /api/cart/remove/{userId}/{productId} – Remove item from cart
GET /api/cart/{userId} – Get cart details

Order APIs
POST /api/orders/checkout/{userId} – Checkout and place order
GET /api/orders/{userId} – View order history
GET /api/orders/details/{orderId} – Get specific order details
PUT /api/orders/{orderId}/status?status=SHIPPED – Update order status (Admin)

Authentication Example

Register User

POST /api/users/register
{
  "name": "Yashwanth",
  "email": "Yash@gmail.com",
  "password": "password123"
}


Login

POST /api/users/login
{
  "email": "yash@gmail.com",
  "password": "password123"
}


Order Checkout Example
POST /api/orders/checkout/1
Authorization: Bearer <user-token>
{
  "paymentMode": "CREDIT_CARD",
  "shippingAddress": "123 Main Street, City"
}


Security Overview

JWT-based authentication and authorization
Stateless session management
Role-based access control using @PreAuthorize
Password hashing with BCrypt
Centralized JwtAuthenticationFilter for token validation
Error Handling
All exceptions are handled through a GlobalExceptionHandler.

Common HTTP Status Codes:

400 – Bad Request
401 – Unauthorized
403 – Forbidden
404 – Not Found
409 – Conflict
500 – Internal Server Error

Testing the API

Register a user and log in using Postman
Copy the JWT token returned from login
Add the token to the Authorization header
Access protected endpoints such as Cart and Order
