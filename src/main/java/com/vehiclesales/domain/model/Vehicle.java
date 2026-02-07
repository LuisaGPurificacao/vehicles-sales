package com.vehiclesales.domain.model;

import java.math.BigDecimal;

public class Vehicle {
    private Long id;
    private String brand;
    private String model;
    private Integer year;
    private BigDecimal price;
    private Status status;

    public enum Status {
        AVAILABLE, SOLD
    }

    public Vehicle() {
    }

    public Vehicle(Long id, String brand, String model, Integer year, BigDecimal price, Status status) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.price = price;
        this.status = status;
    }

    public static VehicleBuilder builder() {
        return new VehicleBuilder();
    }

    public boolean isAvailable() {
        return this.status == Status.AVAILABLE;
    }

    public void markAsSold() {
        this.status = Status.SOLD;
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

    public static class VehicleBuilder {
        private Long id;
        private String brand;
        private String model;
        private Integer year;
        private BigDecimal price;
        private Status status;

        VehicleBuilder() {
        }

        public VehicleBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public VehicleBuilder brand(String brand) {
            this.brand = brand;
            return this;
        }

        public VehicleBuilder model(String model) {
            this.model = model;
            return this;
        }

        public VehicleBuilder year(Integer year) {
            this.year = year;
            return this;
        }

        public VehicleBuilder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public VehicleBuilder status(Status status) {
            this.status = status;
            return this;
        }

        public Vehicle build() {
            return new Vehicle(id, brand, model, year, price, status);
        }
    }
}
