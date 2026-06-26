package com.supplychain.scmapp.fleet.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VehicleRequest {

    @NotBlank(message = "Vehicle number is required")
    private String vehicleNumber;

    @NotBlank(message = "Make is required")
    private String make;

    @NotBlank(message = "Model is required")
    private String model;

    @NotNull(message = "Year is required")
    @Min(value = 2000, message = "Year must be 2000 or later")
    private Integer year;

    @NotBlank(message = "Vehicle type is required")
    private String type;

    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be positive")
    private Double capacityTons;

    private String assignedDriverName;

    private String assignedDriverPhone;

    private Double currentOdometerKm;

    private LocalDateTime lastMaintenanceDate;

    private LocalDateTime nextMaintenanceDue;

    private String insuranceNumber;

    private LocalDateTime insuranceExpiry;

    private String notes;
}