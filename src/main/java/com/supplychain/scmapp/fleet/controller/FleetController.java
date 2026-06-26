package com.supplychain.scmapp.fleet.controller;

import com.supplychain.scmapp.common.response.ApiResponse;
import com.supplychain.scmapp.fleet.dto.MaintenanceRequest;
import com.supplychain.scmapp.fleet.dto.VehicleRequest;
import com.supplychain.scmapp.fleet.dto.VehicleResponse;
import com.supplychain.scmapp.fleet.service.FleetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fleet")
@RequiredArgsConstructor
public class FleetController {

    private final FleetService fleetService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VehicleResponse>> addVehicle(
            @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vehicle added successfully",
                        fleetService.addVehicle(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Page<VehicleResponse>>> getAllVehicles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Vehicles fetched successfully",
                fleetService.getAllVehicles(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VehicleResponse>> getVehicleById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Vehicle fetched successfully",
                fleetService.getVehicleById(id)));
    }

    @GetMapping("/number/{vehicleNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VehicleResponse>> getVehicleByNumber(
            @PathVariable String vehicleNumber) {
        return ResponseEntity.ok(ApiResponse.success("Vehicle fetched successfully",
                fleetService.getVehicleByNumber(vehicleNumber)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VehicleResponse>> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Vehicle updated successfully",
                fleetService.updateVehicle(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VehicleResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.success("Vehicle status updated",
                fleetService.updateStatus(id, status)));
    }

    @PatchMapping("/{id}/maintenance")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VehicleResponse>> recordMaintenance(
            @PathVariable Long id,
            @Valid @RequestBody MaintenanceRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Maintenance recorded successfully",
                fleetService.recordMaintenance(id, request)));
    }

    @PatchMapping("/{id}/assign-driver")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VehicleResponse>> assignDriver(
            @PathVariable Long id,
            @RequestParam String driverName,
            @RequestParam String driverPhone) {
        return ResponseEntity.ok(ApiResponse.success("Driver assigned successfully",
                fleetService.assignDriver(id, driverName, driverPhone)));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Page<VehicleResponse>>> getVehiclesByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Vehicles fetched successfully",
                fleetService.getVehiclesByStatus(status, page, size)));
    }

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getAvailableVehicles() {
        return ResponseEntity.ok(ApiResponse.success("Available vehicles fetched",
                fleetService.getAvailableVehicles()));
    }

    @GetMapping("/alerts/maintenance-due")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getVehiclesDueForMaintenance() {
        return ResponseEntity.ok(ApiResponse.success("Vehicles due for maintenance fetched",
                fleetService.getVehiclesDueForMaintenance()));
    }

    @GetMapping("/alerts/expired-insurance")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getExpiredInsurance() {
        return ResponseEntity.ok(ApiResponse.success("Vehicles with expired insurance fetched",
                fleetService.getVehiclesWithExpiredInsurance()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteVehicle(@PathVariable Long id) {
        fleetService.deleteVehicle(id);
        return ResponseEntity.ok(ApiResponse.success("Vehicle deleted successfully", null));
    }
}