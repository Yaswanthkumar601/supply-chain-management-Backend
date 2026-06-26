package com.supplychain.scmapp.fleet.dto;

import com.supplychain.scmapp.fleet.model.VehicleStatus;
import com.supplychain.scmapp.fleet.model.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {

    private Long id;
    private String vehicleNumber;
    private String make;
    private String model;
    private Integer year;
    private VehicleType type;
    private Double capacityTons;
    private String assignedDriverName;
    private String assignedDriverPhone;
    private VehicleStatus status;
    private Double currentOdometerKm;
    private LocalDateTime lastMaintenanceDate;
    private LocalDateTime nextMaintenanceDue;
    private String insuranceNumber;
    private LocalDateTime insuranceExpiry;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}