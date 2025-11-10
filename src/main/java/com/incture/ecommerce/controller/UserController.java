package com.incture.ecommerce.controller;

import com.incture.ecommerce.dto.ApiResponse;
import com.incture.ecommerce.dto.LoginRequest;
import com.incture.ecommerce.dto.LoginResponse;
import com.incture.ecommerce.dto.UpdatePasswordRequest;
import com.incture.ecommerce.dto.UserRegistrationRequest;
import com.incture.ecommerce.dto.UserResponse;
import com.incture.ecommerce.dto.UserUpdateRequest;
import com.incture.ecommerce.service.UserService;
import jakarta.validation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        UserResponse response = userService.registerUser(request);
        return new ResponseEntity<>(new ApiResponse(true, "User registered successfully", response, null), 
                                    HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.loginUser(request);
        // Returns the mock token for successful login
        return ResponseEntity.ok(response); 
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserProfile(@PathVariable Long id) {
        UserResponse response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUserProfile(
            @PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        UserResponse response = userService.updateUser(id, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<ApiResponse> changePassword(
            @PathVariable Long id, @Valid @RequestBody UpdatePasswordRequest request) {
        userService.changePassword(id, request);
        return new ResponseEntity<>(new ApiResponse(true, "Password updated successfully", null, null),
                                    HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return new ResponseEntity<>(new ApiResponse(true, "User deleted successfully", null, null), 
                                    HttpStatus.OK);
    }
}