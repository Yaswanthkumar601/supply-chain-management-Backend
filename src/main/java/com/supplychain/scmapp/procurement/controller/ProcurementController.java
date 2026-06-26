package com.supplychain.scmapp.procurement.controller;

import com.supplychain.scmapp.common.response.ApiResponse;
import com.supplychain.scmapp.procurement.dto.ApprovalRequest;
import com.supplychain.scmapp.procurement.dto.ProcurementRequest;
import com.supplychain.scmapp.procurement.dto.ProcurementResponse;
import com.supplychain.scmapp.procurement.service.ProcurementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/procurement")
@RequiredArgsConstructor
public class ProcurementController {

    private final ProcurementService procurementService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ProcurementResponse>> createPO(
            @Valid @RequestBody ProcurementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Purchase order created",
                        procurementService.createPO(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Page<ProcurementResponse>>> getAllPOs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Purchase orders fetched",
                procurementService.getAllPOs(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ProcurementResponse>> getPOById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Purchase order fetched",
                procurementService.getPOById(id)));
    }

    @GetMapping("/number/{poNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ProcurementResponse>> getPOByNumber(
            @PathVariable String poNumber) {
        return ResponseEntity.ok(ApiResponse.success("Purchase order fetched",
                procurementService.getPOByNumber(poNumber)));
    }

    @PatchMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ProcurementResponse>> submitPO(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Purchase order submitted",
                procurementService.submitPO(id)));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProcurementResponse>> approvePO(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Purchase order approved",
                procurementService.approvePO(id, request)));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProcurementResponse>> rejectPO(
            @PathVariable Long id,
            @RequestParam String reason) {
        return ResponseEntity.ok(ApiResponse.success("Purchase order rejected",
                procurementService.rejectPO(id, reason)));
    }

    @PatchMapping("/{id}/order")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ProcurementResponse>> markAsOrdered(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Purchase order marked as ordered",
                procurementService.markAsOrdered(id)));
    }

    @PatchMapping("/{id}/receive")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<ProcurementResponse>> markAsReceived(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Purchase order marked as received",
                procurementService.markAsReceived(id)));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ProcurementResponse>> cancelPO(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Purchase order cancelled",
                procurementService.cancelPO(id)));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Page<ProcurementResponse>>> getPOsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Purchase orders fetched",
                procurementService.getPOsByStatus(status, page, size)));
    }

    @GetMapping("/supplier/{supplierId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Page<ProcurementResponse>>> getPOsBySupplier(
            @PathVariable Long supplierId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Purchase orders fetched",
                procurementService.getPOsBySupplier(supplierId, page, size)));
    }
}