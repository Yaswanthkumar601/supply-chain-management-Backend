package com.supplychain.scmapp.procurement.dto;

import com.supplychain.scmapp.procurement.model.POStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcurementResponse {

    private Long id;
    private String poNumber;
    private Long supplierId;
    private String supplierName;
    private String itemDescription;
    private Integer quantity;
    private Double unitPrice;
    private Double totalAmount;
    private String deliveryAddress;
    private LocalDateTime expectedDeliveryDate;
    private POStatus status;
    private String approvedBy;
    private LocalDateTime approvedAt;
    private String rejectionReason;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}