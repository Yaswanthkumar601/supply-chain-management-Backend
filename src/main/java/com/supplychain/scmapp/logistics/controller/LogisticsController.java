package com.supplychain.scmapp.logistics.controller;

import com.supplychain.scmapp.common.response.ApiResponse;
import com.supplychain.scmapp.logistics.dto.PODRequest;
import com.supplychain.scmapp.logistics.dto.ShipmentRequest;
import com.supplychain.scmapp.logistics.dto.ShipmentResponse;
import com.supplychain.scmapp.logistics.service.LogisticsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class LogisticsController {

    private final LogisticsService logisticsService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ShipmentResponse>> createShipment(
            @Valid @RequestBody ShipmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Shipment created successfully",
                        logisticsService.createShipment(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<Page<ShipmentResponse>>> getAllShipments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Shipments fetched successfully",
                logisticsService.getAllShipments(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<ShipmentResponse>> getShipmentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Shipment fetched successfully",
                logisticsService.getShipmentById(id)));
    }

    @GetMapping("/track/{trackingNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<ShipmentResponse>> trackShipment(
            @PathVariable String trackingNumber) {
        return ResponseEntity.ok(ApiResponse.success("Shipment tracked successfully",
                logisticsService.getShipmentByTracking(trackingNumber)));
    }

    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<ShipmentResponse>> getShipmentByOrder(
            @PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success("Shipment fetched successfully",
                logisticsService.getShipmentByOrderId(orderId)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<ShipmentResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.success("Shipment status updated",
                logisticsService.updateStatus(id, status)));
    }

    @PatchMapping("/{id}/deliver")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<ShipmentResponse>> confirmDelivery(
            @PathVariable Long id,
            @Valid @RequestBody PODRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Delivery confirmed successfully",
                logisticsService.confirmDelivery(id, request)));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<Page<ShipmentResponse>>> getByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Shipments fetched successfully",
                logisticsService.getShipmentsByStatus(status, page, size)));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<List<ShipmentResponse>>> getActiveShipments() {
        return ResponseEntity.ok(ApiResponse.success("Active shipments fetched",
                logisticsService.getActiveShipments()));
    }

    @GetMapping("/alerts/delayed")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<ShipmentResponse>>> getDelayedShipments() {
        return ResponseEntity.ok(ApiResponse.success("Delayed shipments fetched",
                logisticsService.getDelayedShipments()));
    }
}