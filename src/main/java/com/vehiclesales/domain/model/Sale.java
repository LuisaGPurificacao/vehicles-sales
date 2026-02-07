package com.vehiclesales.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Sale {
    private Long id;
    private User buyer;
    private Vehicle vehicle;
    private BigDecimal value;
    private LocalDateTime date;
    private Status status;

    public enum Status {
        CONFIRMED, CANCELLED
    }

    public Sale() {
    }

    public Sale(Long id, User buyer, Vehicle vehicle, BigDecimal value, LocalDateTime date, Status status) {
        this.id = id;
        this.buyer = buyer;
        this.vehicle = vehicle;
        this.value = value;
        this.date = date;
        this.status = status;
    }

    public static SaleBuilder builder() {
        return new SaleBuilder();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getBuyer() {
        return buyer;
    }

    public void setBuyer(User buyer) {
        this.buyer = buyer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public static class SaleBuilder {
        private Long id;
        private User buyer;
        private Vehicle vehicle;
        private BigDecimal value;
        private LocalDateTime date;
        private Status status;

        SaleBuilder() {
        }

        public SaleBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public SaleBuilder buyer(User buyer) {
            this.buyer = buyer;
            return this;
        }

        public SaleBuilder vehicle(Vehicle vehicle) {
            this.vehicle = vehicle;
            return this;
        }

        public SaleBuilder value(BigDecimal value) {
            this.value = value;
            return this;
        }

        public SaleBuilder date(LocalDateTime date) {
            this.date = date;
            return this;
        }

        public SaleBuilder status(Status status) {
            this.status = status;
            return this;
        }

        public Sale build() {
            return new Sale(id, buyer, vehicle, value, date, status);
        }
    }
}
