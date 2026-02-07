package com.vehiclesales.web.controller;

import com.vehiclesales.application.service.UserService;
import com.vehiclesales.domain.model.User;
import com.vehiclesales.web.dto.Dtos;
import com.vehiclesales.web.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Dtos.UserResponse>> getUser(@PathVariable Long id, HttpServletRequest request) {
        User user = userService.getUser(id);
        return ResponseEntity.ok(ApiResponse.success(Dtos.UserResponse.from(user), request.getRequestURI()));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Dtos.UserResponse>> getCurrentUser(Authentication authentication,
            HttpServletRequest request) {
        return ResponseEntity.notFound().build();
    }
}
