package com.supplychain.scmapp.warehouse.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class WarehouseRequest {

    @NotBlank(message = "Warehouse name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    private String city;

    private String state;

    private String country;

    private String managerName;

    @Email(message = "Enter a valid email")
    private String managerEmail;

    private String phone;

    @NotNull(message = "Total capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer totalCapacity;

    private Integer usedCapacity;

    private String notes;
}