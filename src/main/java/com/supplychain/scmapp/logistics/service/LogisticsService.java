package com.supplychain.scmapp.logistics.service;

import com.supplychain.scmapp.common.exception.ResourceNotFoundException;
import com.supplychain.scmapp.logistics.dto.PODRequest;
import com.supplychain.scmapp.logistics.dto.ShipmentRequest;
import com.supplychain.scmapp.logistics.dto.ShipmentResponse;
import com.supplychain.scmapp.logistics.model.Shipment;
import com.supplychain.scmapp.logistics.model.ShipmentStatus;
import com.supplychain.scmapp.logistics.repository.LogisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LogisticsService {

    private final LogisticsRepository logisticsRepository;

    public ShipmentResponse createShipment(ShipmentRequest request) {
        if (logisticsRepository.existsByOrderId(request.getOrderId())) {
            throw new RuntimeException("A shipment already exists for order: " + request.getOrderNumber());
        }

        Shipment shipment = Shipment.builder()
                .orderId(request.getOrderId())
                .orderNumber(request.getOrderNumber())
                .carrierName(request.getCarrierName())
                .carrierTrackingId(request.getCarrierTrackingId())
                .originAddress(request.getOriginAddress())
                .destinationAddress(request.getDestinationAddress())
                .recipientName(request.getRecipientName())
                .recipientPhone(request.getRecipientPhone())
                .weightKg(request.getWeightKg())
                .dimensions(request.getDimensions())
                .estimatedDelivery(request.getEstimatedDelivery())
                .notes(request.getNotes())
                .status(ShipmentStatus.PENDING)
                .build();

        return mapToResponse(logisticsRepository.save(shipment));
    }

    public Page<ShipmentResponse> getAllShipments(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return logisticsRepository.findAll(pageable).map(this::mapToResponse);
    }

    public ShipmentResponse getShipmentById(Long id) {
        Shipment shipment = logisticsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", id));
        return mapToResponse(shipment);
    }

    public ShipmentResponse getShipmentByTracking(String trackingNumber) {
        Shipment shipment = logisticsRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "trackingNumber", trackingNumber));
        return mapToResponse(shipment);
    }

    public ShipmentResponse getShipmentByOrderId(Long orderId) {
        Shipment shipment = logisticsRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "orderId", orderId));
        return mapToResponse(shipment);
    }

    public ShipmentResponse updateStatus(Long id, String status) {
        Shipment shipment = logisticsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", id));

        if (shipment.getStatus() == ShipmentStatus.DELIVERED) {
            throw new RuntimeException("Cannot update a delivered shipment");
        }
        if (shipment.getStatus() == ShipmentStatus.RETURNED) {
            throw new RuntimeException("Cannot update a returned shipment");
        }

        try {
            shipment.setStatus(ShipmentStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }

        return mapToResponse(logisticsRepository.save(shipment));
    }

    public ShipmentResponse confirmDelivery(Long id, PODRequest request) {
        Shipment shipment = logisticsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", id));

        if (shipment.getStatus() != ShipmentStatus.OUT_FOR_DELIVERY) {
            throw new RuntimeException("Only OUT_FOR_DELIVERY shipments can be confirmed as delivered");
        }

        shipment.setStatus(ShipmentStatus.DELIVERED);
        shipment.setActualDelivery(LocalDateTime.now());
        shipment.setProofOfDelivery(request.getProofOfDelivery());
        if (request.getNotes() != null)
            shipment.setNotes(request.getNotes());

        return mapToResponse(logisticsRepository.save(shipment));
    }

    public Page<ShipmentResponse> getShipmentsByStatus(String status, int page, int size) {
        try {
            ShipmentStatus shipmentStatus = ShipmentStatus.valueOf(status.toUpperCase());
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            return logisticsRepository.findByStatus(shipmentStatus, pageable).map(this::mapToResponse);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }
    }

    public List<ShipmentResponse> getActiveShipments() {
        return logisticsRepository.findActiveShipments()
                .stream().map(this::mapToResponse).toList();
    }

    public List<ShipmentResponse> getDelayedShipments() {
        return logisticsRepository.findDelayedShipments()
                .stream().map(this::mapToResponse).toList();
    }

    private ShipmentResponse mapToResponse(Shipment shipment) {
        return ShipmentResponse.builder()
                .id(shipment.getId())
                .trackingNumber(shipment.getTrackingNumber())
                .orderId(shipment.getOrderId())
                .orderNumber(shipment.getOrderNumber())
                .carrierName(shipment.getCarrierName())
                .carrierTrackingId(shipment.getCarrierTrackingId())
                .originAddress(shipment.getOriginAddress())
                .destinationAddress(shipment.getDestinationAddress())
                .recipientName(shipment.getRecipientName())
                .recipientPhone(shipment.getRecipientPhone())
                .status(shipment.getStatus())
                .weightKg(shipment.getWeightKg())
                .dimensions(shipment.getDimensions())
                .estimatedDelivery(shipment.getEstimatedDelivery())
                .actualDelivery(shipment.getActualDelivery())
                .proofOfDelivery(shipment.getProofOfDelivery())
                .notes(shipment.getNotes())
                .createdAt(shipment.getCreatedAt())
                .updatedAt(shipment.getUpdatedAt())
                .build();
    }
}