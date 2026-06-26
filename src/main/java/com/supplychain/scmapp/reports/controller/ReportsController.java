package com.supplychain.scmapp.reports.controller;

import com.supplychain.scmapp.common.response.ApiResponse;
import com.supplychain.scmapp.reports.dto.ReportResponse;
import com.supplychain.scmapp.reports.service.ReportsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportsController {

    private final ReportsService reportsService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ReportResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard summary fetched",
                reportsService.getDashboardSummary()));
    }

    @GetMapping("/orders")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ReportResponse>> getOrderReport() {
        return ResponseEntity.ok(ApiResponse.success("Order report fetched",
                reportsService.getOrderSummary()));
    }

    @GetMapping("/inventory")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ReportResponse>> getInventoryReport() {
        return ResponseEntity.ok(ApiResponse.success("Inventory report fetched",
                reportsService.getInventorySummary()));
    }

    @GetMapping("/suppliers")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ReportResponse>> getSupplierReport() {
        return ResponseEntity.ok(ApiResponse.success("Supplier report fetched",
                reportsService.getSupplierSummary()));
    }

    @GetMapping("/procurement")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ReportResponse>> getProcurementReport() {
        return ResponseEntity.ok(ApiResponse.success("Procurement report fetched",
                reportsService.getProcurementSummary()));
    }

    @GetMapping("/warehouses")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ReportResponse>> getWarehouseReport() {
        return ResponseEntity.ok(ApiResponse.success("Warehouse report fetched",
                reportsService.getWarehouseSummary()));
    }

    @GetMapping("/logistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ReportResponse>> getLogisticsReport() {
        return ResponseEntity.ok(ApiResponse.success("Logistics report fetched",
                reportsService.getLogisticsSummary()));
    }

    @GetMapping("/fleet")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<ReportResponse>> getFleetReport() {
        return ResponseEntity.ok(ApiResponse.success("Fleet report fetched",
                reportsService.getFleetSummary()));
    }
}