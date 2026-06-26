package com.supplychain.scmapp.inventory.controller;

import com.supplychain.scmapp.common.response.ApiResponse;
import com.supplychain.scmapp.inventory.dto.InventoryRequest;
import com.supplychain.scmapp.inventory.dto.InventoryResponse;
import com.supplychain.scmapp.inventory.dto.StockAdjustmentRequest;
import com.supplychain.scmapp.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<InventoryResponse>> addItem(
            @Valid @RequestBody InventoryRequest request) {
        InventoryResponse response = inventoryService.addItem(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Inventory item added successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<Page<InventoryResponse>>> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Items fetched successfully",
                inventoryService.getAllItems(page, size)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<InventoryResponse>> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Item fetched successfully",
                inventoryService.getItemById(id)));
    }

    @GetMapping("/sku/{sku}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<InventoryResponse>> getItemBySku(@PathVariable String sku) {
        return ResponseEntity.ok(ApiResponse.success("Item fetched successfully",
                inventoryService.getItemBySku(sku)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<InventoryResponse>> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Item updated successfully",
                inventoryService.updateItem(id, request)));
    }

    @PatchMapping("/{id}/adjust-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<InventoryResponse>> adjustStock(
            @PathVariable Long id,
            @Valid @RequestBody StockAdjustmentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Stock adjusted successfully",
                inventoryService.adjustStock(id, request)));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<Page<InventoryResponse>>> getItemsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Items fetched successfully",
                inventoryService.getItemsByStatus(status, page, size)));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAREHOUSE_STAFF')")
    public ResponseEntity<ApiResponse<Page<InventoryResponse>>> searchItems(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Search results fetched",
                inventoryService.searchByName(name, page, size)));
    }

    @GetMapping("/alerts/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getLowStockAlerts() {
        return ResponseEntity.ok(ApiResponse.success("Low stock items fetched",
                inventoryService.getLowStockAlerts()));
    }

    @GetMapping("/alerts/out-of-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getOutOfStockItems() {
        return ResponseEntity.ok(ApiResponse.success("Out of stock items fetched",
                inventoryService.getOutOfStockItems()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteItem(@PathVariable Long id) {
        inventoryService.deleteItem(id);
        return ResponseEntity.ok(ApiResponse.success("Item deleted successfully", null));
    }
}