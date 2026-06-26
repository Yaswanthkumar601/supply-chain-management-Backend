package com.supplychain.scmapp.warehouse.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "warehouses")
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String warehouseCode;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    private String city;

    private String state;

    private String country;

    private String managerName;

    private String managerEmail;

    private String phone;

    @Column(nullable = false)
    private Integer totalCapacity;

    @Column(nullable = false)
    private Integer usedCapacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WarehouseStatus status;

    private String notes;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null)
            status = WarehouseStatus.ACTIVE;
        if (warehouseCode == null)
            warehouseCode = "WH-" + System.currentTimeMillis();
        if (usedCapacity == null)
            usedCapacity = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Integer getAvailableCapacity() {
        return totalCapacity - usedCapacity;
    }

    public Double getOccupancyPercentage() {
        if (totalCapacity == 0)
            return 0.0;
        return (usedCapacity * 100.0) / totalCapacity;
    }
}