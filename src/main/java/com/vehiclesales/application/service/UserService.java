package com.vehiclesales.application.service;

import com.vehiclesales.domain.exception.DomainException;
import com.vehiclesales.domain.model.User;
import com.vehiclesales.domain.repository.UserRepository;
import com.vehiclesales.infrastructure.security.TokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @Transactional
    public User register(User userDescriptor) {
        log.info("Attempting to register new user.");
        if (userRepository.existsByEmail(userDescriptor.getEmail())) {
            log.warn("Registration failed. Email already exists.");
            throw new DomainException("Email already exists");
        }

        User user = User.builder()
                .name(userDescriptor.getName())
                .email(userDescriptor.getEmail())
                .password(passwordEncoder.encode(userDescriptor.getPassword()))
                .role(userDescriptor.getRole() != null ? userDescriptor.getRole() : User.Role.USER)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully. ID: {}", savedUser.getId());
        return savedUser;
    }

    public String login(String email, String password) {
        log.debug("Attempting to login user.");
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        String token = tokenService.generateToken(authentication);
        log.info("User logged in successfully.");
        return token;
    }

    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("User not found: {}", id);
                    return new DomainException("User not found");
                });
    }
}
