package com.vehiclesales.web.controller;

import com.vehiclesales.application.service.UserService;
import com.vehiclesales.domain.model.User;
import com.vehiclesales.web.dto.Dtos;
import com.vehiclesales.web.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Dtos.LoginResponse>> login(@RequestBody @Valid Dtos.LoginRequest request, HttpServletRequest servletRequest) {
        log.info("Login request received.");
        String token = userService.login(request.email(), request.password());
        log.info("Login request completed successfully.");
        return ResponseEntity.ok(ApiResponse.success(new Dtos.LoginResponse(token), servletRequest.getRequestURI()));
    }
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Dtos.UserResponse>> register(@RequestBody @Valid Dtos.UserRequest request, HttpServletRequest servletRequest) {
        log.info("Register request received.");
        User userDescriptor = User.builder()
                .name(request.name())
                .email(request.email())
                .password(request.password())
                .role(request.role())
                .build();
        
        User created = userService.register(userDescriptor);
        log.info("Register request completed successfully.");
        return ResponseEntity.created(URI.create("/users/" + created.getId()))
                .body(ApiResponse.success(Dtos.UserResponse.from(created), servletRequest.getRequestURI()));
    }
}
