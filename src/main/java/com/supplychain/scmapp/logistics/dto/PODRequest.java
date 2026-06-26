package com.supplychain.scmapp.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PODRequest {

    @NotBlank(message = "Proof of delivery reference is required")
    private String proofOfDelivery;

    private String notes;
}