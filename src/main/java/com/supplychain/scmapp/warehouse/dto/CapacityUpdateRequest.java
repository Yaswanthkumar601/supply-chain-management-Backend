package com.supplychain.scmapp.warehouse.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CapacityUpdateRequest {

    @NotNull(message = "Used capacity is required")
    @Min(value = 0, message = "Used capacity cannot be negative")
    private Integer usedCapacity;

    private String reason;
}