package com.vehiclesales.web.controller;

import com.vehiclesales.application.service.SaleService;
import com.vehiclesales.domain.model.Sale;
import com.vehiclesales.domain.model.User;
import com.vehiclesales.domain.repository.UserRepository;
import com.vehiclesales.web.dto.Dtos;
import com.vehiclesales.web.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/sales")
public class SaleController {

        private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SaleController.class);

        private final SaleService saleService;
        private final UserRepository userRepository;

        public SaleController(SaleService saleService, UserRepository userRepository) {
                this.saleService = saleService;
                this.userRepository = userRepository;
        }

        @PostMapping
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<ApiResponse<Dtos.SaleResponse>> create(@RequestBody @Valid Dtos.SaleRequest dto, Authentication authentication, HttpServletRequest request) {
                log.info("Sale request received.");
                User user = userRepository.findByEmail(authentication.getName())
                                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));

                Sale sale = saleService.processSale(user.getId(), dto.vehicleId());
                log.info("Sale request completed successfully.");
                return ResponseEntity.created(URI.create("/sales/" + sale.getId()))
                                .body(ApiResponse.success(Dtos.SaleResponse.from(sale), request.getRequestURI()));
        }

        @GetMapping
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<ApiResponse<List<Dtos.SaleResponse>>> getHistory(Authentication authentication, HttpServletRequest request) {
                log.info("Sale history request received.");
                User user = userRepository.findByEmail(authentication.getName())
                                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));

                boolean isAdmin = authentication.getAuthorities().stream()
                                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

                List<Sale> sales = saleService.getHistory(user.getId(), isAdmin);
                List<Dtos.SaleResponse> response = sales.stream().map(Dtos.SaleResponse::from).toList();
                log.info("Sale history request completed successfully. Found {} records.", sales.size());
                return ResponseEntity.ok(ApiResponse.success(response, request.getRequestURI()));
        }

        @GetMapping("/{id}")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<ApiResponse<Dtos.SaleResponse>> getById(@PathVariable Long id, HttpServletRequest request) {
                log.info("Get sale request received. ID: {}", id);
                Sale sale = saleService.getById(id);
                log.info("Get sale request completed successfully.");
                return ResponseEntity.ok(ApiResponse.success(Dtos.SaleResponse.from(sale), request.getRequestURI()));
        }
}
