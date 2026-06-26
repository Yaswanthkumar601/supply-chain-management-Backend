package com.supplychain.scmapp.logistics.dto;

import com.supplychain.scmapp.logistics.model.ShipmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentResponse {

    private Long id;
    private String trackingNumber;
    private Long orderId;
    private String orderNumber;
    private String carrierName;
    private String carrierTrackingId;
    private String originAddress;
    private String destinationAddress;
    private String recipientName;
    private String recipientPhone;
    private ShipmentStatus status;
    private Double weightKg;
    private String dimensions;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime actualDelivery;
    private String proofOfDelivery;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}