package com.vehiclesales.infrastructure.persistence.entity;

import com.vehiclesales.domain.model.Vehicle.Status;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "app_vehicles")
public class VehicleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String brand;
    private String model;

    @Column(name = "manufacturing_year")
    private Integer year;

    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private Status status;

    public VehicleEntity() {
    }

    public VehicleEntity(Long id, String brand, String model, Integer year, BigDecimal price, Status status) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.price = price;
        this.status = status;
    }

    public static VehicleEntityBuilder builder() {
        return new VehicleEntityBuilder();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public static class VehicleEntityBuilder {
        private Long id;
        private String brand;
        private String model;
        private Integer year;
        private BigDecimal price;
        private Status status;

        VehicleEntityBuilder() {
        }

        public VehicleEntityBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public VehicleEntityBuilder brand(String brand) {
            this.brand = brand;
            return this;
        }

        public VehicleEntityBuilder model(String model) {
            this.model = model;
            return this;
        }

        public VehicleEntityBuilder year(Integer year) {
            this.year = year;
            return this;
        }

        public VehicleEntityBuilder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public VehicleEntityBuilder status(Status status) {
            this.status = status;
            return this;
        }

        public VehicleEntity build() {
            return new VehicleEntity(id, brand, model, year, price, status);
        }
    }
}
