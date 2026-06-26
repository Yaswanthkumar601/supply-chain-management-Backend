package com.supplychain.scmapp.warehouse.dto;

import com.supplychain.scmapp.warehouse.model.WarehouseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseResponse {

    private Long id;
    private String warehouseCode;
    private String name;
    private String address;
    private String city;
    private String state;
    private String country;
    private String managerName;
    private String managerEmail;
    private String phone;
    private Integer totalCapacity;
    private Integer usedCapacity;
    private Integer availableCapacity;
    private Double occupancyPercentage;
    private WarehouseStatus status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}