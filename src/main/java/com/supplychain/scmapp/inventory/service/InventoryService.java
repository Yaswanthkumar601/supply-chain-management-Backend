package com.supplychain.scmapp.inventory.service;

import com.supplychain.scmapp.common.exception.ResourceNotFoundException;
import com.supplychain.scmapp.inventory.dto.InventoryRequest;
import com.supplychain.scmapp.inventory.dto.InventoryResponse;
import com.supplychain.scmapp.inventory.dto.StockAdjustmentRequest;
import com.supplychain.scmapp.inventory.model.Inventory;
import com.supplychain.scmapp.inventory.model.StockStatus;
import com.supplychain.scmapp.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryResponse addItem(InventoryRequest request) {
        if (inventoryRepository.existsBySku(request.getSku())) {
            throw new RuntimeException("SKU already exists: " + request.getSku());
        }

        Inventory inventory = Inventory.builder()
                .sku(request.getSku())
                .productName(request.getProductName())
                .description(request.getDescription())
                .category(request.getCategory())
                .quantityInStock(request.getQuantityInStock())
                .reorderLevel(request.getReorderLevel())
                .unitPrice(request.getUnitPrice())
                .warehouseLocation(request.getWarehouseLocation())
                .stockStatus(StockStatus.IN_STOCK)
                .build();

        return mapToResponse(inventoryRepository.save(inventory));
    }

    public Page<InventoryResponse> getAllItems(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("productName").ascending());
        return inventoryRepository.findAll(pageable).map(this::mapToResponse);
    }

    public InventoryResponse getItemById(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item", "id", id));
        return mapToResponse(inventory);
    }

    public InventoryResponse getItemBySku(String sku) {
        Inventory inventory = inventoryRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item", "sku", sku));
        return mapToResponse(inventory);
    }

    public InventoryResponse updateItem(Long id, InventoryRequest request) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item", "id", id));

        inventory.setProductName(request.getProductName());
        inventory.setDescription(request.getDescription());
        inventory.setCategory(request.getCategory());
        inventory.setQuantityInStock(request.getQuantityInStock());
        inventory.setReorderLevel(request.getReorderLevel());
        inventory.setUnitPrice(request.getUnitPrice());
        inventory.setWarehouseLocation(request.getWarehouseLocation());

        return mapToResponse(inventoryRepository.save(inventory));
    }

    public InventoryResponse adjustStock(Long id, StockAdjustmentRequest request) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item", "id", id));

        int newQuantity = inventory.getQuantityInStock() + request.getQuantity();
        if (newQuantity < 0) {
            throw new RuntimeException("Insufficient stock. Available: " + inventory.getQuantityInStock());
        }

        inventory.setQuantityInStock(newQuantity);
        return mapToResponse(inventoryRepository.save(inventory));
    }

    public Page<InventoryResponse> getItemsByStatus(String status, int page, int size) {
        try {
            StockStatus stockStatus = StockStatus.valueOf(status.toUpperCase());
            Pageable pageable = PageRequest.of(page, size, Sort.by("productName").ascending());
            return inventoryRepository.findByStockStatus(stockStatus, pageable).map(this::mapToResponse);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid stock status: " + status);
        }
    }

    public Page<InventoryResponse> searchByName(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("productName").ascending());
        return inventoryRepository.findByProductNameContainingIgnoreCase(name, pageable)
                .map(this::mapToResponse);
    }

    public List<InventoryResponse> getLowStockAlerts() {
        return inventoryRepository.findLowStockItems()
                .stream().map(this::mapToResponse).toList();
    }

    public List<InventoryResponse> getOutOfStockItems() {
        return inventoryRepository.findOutOfStockItems()
                .stream().map(this::mapToResponse).toList();
    }

    public void deleteItem(Long id) {
        if (!inventoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Inventory item", "id", id);
        }
        inventoryRepository.deleteById(id);
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        return InventoryResponse.builder()
                .id(inventory.getId())
                .sku(inventory.getSku())
                .productName(inventory.getProductName())
                .description(inventory.getDescription())
                .category(inventory.getCategory())
                .quantityInStock(inventory.getQuantityInStock())
                .reorderLevel(inventory.getReorderLevel())
                .unitPrice(inventory.getUnitPrice())
                .warehouseLocation(inventory.getWarehouseLocation())
                .stockStatus(inventory.getStockStatus())
                .createdAt(inventory.getCreatedAt())
                .updatedAt(inventory.getUpdatedAt())
                .build();
    }
}