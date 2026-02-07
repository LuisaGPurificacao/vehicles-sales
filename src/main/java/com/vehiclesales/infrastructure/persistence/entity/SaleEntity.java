package com.vehiclesales.infrastructure.persistence.entity;

import com.vehiclesales.domain.model.Sale.Status;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_sales")
public class SaleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private UserEntity buyer;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private VehicleEntity vehicle;

    @Column(name = "sale_value", nullable = false)
    private BigDecimal value;
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    private Status status;

    public SaleEntity() {
    }

    public SaleEntity(Long id, UserEntity buyer, VehicleEntity vehicle, BigDecimal value, LocalDateTime date,
            Status status) {
        this.id = id;
        this.buyer = buyer;
        this.vehicle = vehicle;
        this.value = value;
        this.date = date;
        this.status = status;
    }

    public static SaleEntityBuilder builder() {
        return new SaleEntityBuilder();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserEntity getBuyer() {
        return buyer;
    }

    public void setBuyer(UserEntity buyer) {
        this.buyer = buyer;
    }

    public VehicleEntity getVehicle() {
        return vehicle;
    }

    public void setVehicle(VehicleEntity vehicle) {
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

    public static class SaleEntityBuilder {
        private Long id;
        private UserEntity buyer;
        private VehicleEntity vehicle;
        private BigDecimal value;
        private LocalDateTime date;
        private Status status;

        SaleEntityBuilder() {
        }

        public SaleEntityBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public SaleEntityBuilder buyer(UserEntity buyer) {
            this.buyer = buyer;
            return this;
        }

        public SaleEntityBuilder vehicle(VehicleEntity vehicle) {
            this.vehicle = vehicle;
            return this;
        }

        public SaleEntityBuilder value(BigDecimal value) {
            this.value = value;
            return this;
        }

        public SaleEntityBuilder date(LocalDateTime date) {
            this.date = date;
            return this;
        }

        public SaleEntityBuilder status(Status status) {
            this.status = status;
            return this;
        }

        public SaleEntity build() {
            return new SaleEntity(id, buyer, vehicle, value, date, status);
        }
    }
}
