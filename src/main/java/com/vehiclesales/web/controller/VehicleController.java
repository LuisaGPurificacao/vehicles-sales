package com.vehiclesales.web.controller;

import com.vehiclesales.application.service.VehicleService;
import com.vehiclesales.domain.model.Vehicle;
import com.vehiclesales.web.dto.Dtos;
import com.vehiclesales.web.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VehicleController.class);

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Dtos.VehicleResponse>>> search(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            HttpServletRequest request) {
        log.info("Search request received. Brand: {}, Year: {}", brand, year);
        List<Vehicle> vehicles = vehicleService.search(brand, year, minPrice, maxPrice);
        List<Dtos.VehicleResponse> response = vehicles.stream().map(Dtos.VehicleResponse::from).toList();
        log.info("Search request completed successfully. Found {} vehicles.", vehicles.size());
        return ResponseEntity.ok(ApiResponse.success(response, request.getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Dtos.VehicleResponse>> getById(@PathVariable Long id,
            HttpServletRequest request) {
        log.info("Get vehicle request received. ID: {}", id);
        Vehicle vehicle = vehicleService.getById(id);
        log.info("Get vehicle request completed successfully.");
        return ResponseEntity.ok(ApiResponse.success(Dtos.VehicleResponse.from(vehicle), request.getRequestURI()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Dtos.VehicleResponse>> create(@RequestBody @Valid Dtos.VehicleRequest dto,
            HttpServletRequest request) {
        log.info("Create vehicle request received: {} {}", dto.brand(), dto.model());
        Vehicle created = vehicleService.create(dto.toDomain());
        log.info("Create vehicle request completed successfully.");
        return ResponseEntity.created(URI.create("/vehicles/" + created.getId()))
                .body(ApiResponse.success(Dtos.VehicleResponse.from(created), request.getRequestURI()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Dtos.VehicleResponse>> update(@PathVariable Long id,
            @RequestBody @Valid Dtos.VehicleRequest dto, HttpServletRequest request) {
        log.info("Update vehicle request received. ID: {}", id);
        Vehicle updated = vehicleService.update(id, dto.toDomain());
        log.info("Update vehicle request completed successfully.");
        return ResponseEntity.ok(ApiResponse.success(Dtos.VehicleResponse.from(updated), request.getRequestURI()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, HttpServletRequest request) {
        log.info("Delete vehicle request received. ID: {}", id);
        vehicleService.delete(id);
        log.info("Delete vehicle request completed successfully.");
        return ResponseEntity.ok(ApiResponse.success(null, request.getRequestURI()));
    }
}
