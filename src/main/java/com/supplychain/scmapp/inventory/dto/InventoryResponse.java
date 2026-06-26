package com.supplychain.scmapp.inventory.dto;

import com.supplychain.scmapp.inventory.model.StockStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse {

    private Long id;
    private String sku;
    private String productName;
    private String description;
    private String category;
    private Integer quantityInStock;
    private Integer reorderLevel;
    private Double unitPrice;
    private String warehouseLocation;
    private StockStatus stockStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}