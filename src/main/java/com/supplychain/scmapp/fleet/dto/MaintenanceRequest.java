package com.supplychain.scmapp.fleet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MaintenanceRequest {

    @NotNull(message = "Last maintenance date is required")
    private LocalDateTime lastMaintenanceDate;

    @NotNull(message = "Next maintenance due date is required")
    private LocalDateTime nextMaintenanceDue;

    private Double currentOdometerKm;

    private String notes;
}