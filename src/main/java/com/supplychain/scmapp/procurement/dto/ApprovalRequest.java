package com.supplychain.scmapp.procurement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApprovalRequest {

    @NotBlank(message = "Approved by is required")
    private String approvedBy;

    private String notes;
}