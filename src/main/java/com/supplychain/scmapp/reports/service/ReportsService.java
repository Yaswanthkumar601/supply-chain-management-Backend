package com.supplychain.scmapp.reports.service;

import com.supplychain.scmapp.fleet.repository.FleetRepository;
import com.supplychain.scmapp.inventory.model.StockStatus;
import com.supplychain.scmapp.inventory.repository.InventoryRepository;
import com.supplychain.scmapp.logistics.model.ShipmentStatus;
import com.supplychain.scmapp.logistics.repository.LogisticsRepository;
import com.supplychain.scmapp.order.model.OrderStatus;
import com.supplychain.scmapp.order.repository.OrderRepository;
import com.supplychain.scmapp.procurement.repository.ProcurementRepository;
import com.supplychain.scmapp.reports.dto.ReportResponse;
import com.supplychain.scmapp.supplier.model.SupplierStatus;
import com.supplychain.scmapp.supplier.repository.SupplierRepository;
import com.supplychain.scmapp.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportsService {

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProcurementRepository procurementRepository;
    private final WarehouseRepository warehouseRepository;
    private final LogisticsRepository logisticsRepository;
    private final FleetRepository fleetRepository;

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public ReportResponse getOrderSummary() {
        Map<String, Object> summary = new HashMap<>();

        long total = orderRepository.count();
        summary.put("totalOrders", total);
        summary.put("placed",
                orderRepository.findByStatus(OrderStatus.PLACED, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("confirmed",
                orderRepository.findByStatus(OrderStatus.CONFIRMED, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("processing",
                orderRepository.findByStatus(OrderStatus.PROCESSING, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("shipped",
                orderRepository.findByStatus(OrderStatus.SHIPPED, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("delivered",
                orderRepository.findByStatus(OrderStatus.DELIVERED, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("cancelled",
                orderRepository.findByStatus(OrderStatus.CANCELLED, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());

        return ReportResponse.builder()
                .reportName("Order Summary Report")
                .generatedAt(now())
                .summary(summary)
                .build();
    }

    public ReportResponse getInventorySummary() {
        Map<String, Object> summary = new HashMap<>();

        summary.put("totalItems", inventoryRepository.count());
        summary.put("inStock",
                inventoryRepository
                        .findByStockStatus(StockStatus.IN_STOCK, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("lowStock",
                inventoryRepository
                        .findByStockStatus(StockStatus.LOW_STOCK, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("outOfStock",
                inventoryRepository
                        .findByStockStatus(StockStatus.OUT_OF_STOCK, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("lowStockItems", inventoryRepository.findLowStockItems());
        summary.put("outOfStockItems", inventoryRepository.findOutOfStockItems());

        return ReportResponse.builder()
                .reportName("Inventory Summary Report")
                .generatedAt(now())
                .summary(summary)
                .build();
    }

    public ReportResponse getSupplierSummary() {
        Map<String, Object> summary = new HashMap<>();

        summary.put("totalSuppliers", supplierRepository.count());
        summary.put("active",
                supplierRepository
                        .findByStatus(SupplierStatus.ACTIVE, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("inactive",
                supplierRepository
                        .findByStatus(SupplierStatus.INACTIVE, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("pendingApproval", supplierRepository
                .findByStatus(SupplierStatus.PENDING_APPROVAL, org.springframework.data.domain.Pageable.unpaged())
                .getTotalElements());
        summary.put("blacklisted",
                supplierRepository
                        .findByStatus(SupplierStatus.BLACKLISTED, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());

        return ReportResponse.builder()
                .reportName("Supplier Summary Report")
                .generatedAt(now())
                .summary(summary)
                .build();
    }

    public ReportResponse getProcurementSummary() {
        Map<String, Object> summary = new HashMap<>();

        summary.put("totalPurchaseOrders", procurementRepository.count());

        Double pendingSpend = procurementRepository.getTotalPendingSpend();
        Double receivedSpend = procurementRepository.getTotalReceivedSpend();
        summary.put("totalPendingSpend", pendingSpend != null ? pendingSpend : 0.0);
        summary.put("totalReceivedSpend", receivedSpend != null ? receivedSpend : 0.0);

        return ReportResponse.builder()
                .reportName("Procurement Summary Report")
                .generatedAt(now())
                .summary(summary)
                .build();
    }

    public ReportResponse getWarehouseSummary() {
        Map<String, Object> summary = new HashMap<>();

        summary.put("totalWarehouses", warehouseRepository.count());
        summary.put("fullWarehouses", warehouseRepository.findFullWarehouses().size());
        summary.put("nearlyFullWarehouses", warehouseRepository.findNearlyFullWarehouses().size());
        summary.put("nearlyFullDetails", warehouseRepository.findNearlyFullWarehouses());

        return ReportResponse.builder()
                .reportName("Warehouse Summary Report")
                .generatedAt(now())
                .summary(summary)
                .build();
    }

    public ReportResponse getLogisticsSummary() {
        Map<String, Object> summary = new HashMap<>();

        summary.put("totalShipments", logisticsRepository.count());
        summary.put("pending",
                logisticsRepository
                        .findByStatus(ShipmentStatus.PENDING, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("inTransit",
                logisticsRepository
                        .findByStatus(ShipmentStatus.IN_TRANSIT, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("delivered",
                logisticsRepository
                        .findByStatus(ShipmentStatus.DELIVERED, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements());
        summary.put("failedDelivery", logisticsRepository
                .findByStatus(ShipmentStatus.FAILED_DELIVERY, org.springframework.data.domain.Pageable.unpaged())
                .getTotalElements());
        summary.put("activeShipments", logisticsRepository.findActiveShipments().size());
        summary.put("delayedShipments", logisticsRepository.findDelayedShipments().size());

        return ReportResponse.builder()
                .reportName("Logistics Summary Report")
                .generatedAt(now())
                .summary(summary)
                .build();
    }

    public ReportResponse getFleetSummary() {
        Map<String, Object> summary = new HashMap<>();

        summary.put("totalVehicles", fleetRepository.count());
        summary.put("availableVehicles", fleetRepository.findAvailableVehicles().size());
        summary.put("maintenanceDue", fleetRepository.findVehiclesDueForMaintenance().size());
        summary.put("expiredInsurance", fleetRepository.findVehiclesWithExpiredInsurance().size());
        summary.put("maintenanceDueDetails", fleetRepository.findVehiclesDueForMaintenance());
        summary.put("expiredInsuranceDetails", fleetRepository.findVehiclesWithExpiredInsurance());

        return ReportResponse.builder()
                .reportName("Fleet Summary Report")
                .generatedAt(now())
                .summary(summary)
                .build();
    }

    public ReportResponse getDashboardSummary() {
        Map<String, Object> summary = new HashMap<>();

        summary.put("orders", Map.of(
                "total", orderRepository.count(),
                "delivered",
                orderRepository.findByStatus(OrderStatus.DELIVERED, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements(),
                "cancelled",
                orderRepository.findByStatus(OrderStatus.CANCELLED, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements()));
        summary.put("inventory", Map.of(
                "total", inventoryRepository.count(),
                "lowStock", inventoryRepository.findLowStockItems().size(),
                "outOfStock", inventoryRepository.findOutOfStockItems().size()));
        summary.put("suppliers", Map.of(
                "total", supplierRepository.count(),
                "active",
                supplierRepository
                        .findByStatus(SupplierStatus.ACTIVE, org.springframework.data.domain.Pageable.unpaged())
                        .getTotalElements()));
        summary.put("shipments", Map.of(
                "total", logisticsRepository.count(),
                "active", logisticsRepository.findActiveShipments().size(),
                "delayed", logisticsRepository.findDelayedShipments().size()));
        summary.put("warehouses", Map.of(
                "total", warehouseRepository.count(),
                "nearlyFull", warehouseRepository.findNearlyFullWarehouses().size()));
        summary.put("fleet", Map.of(
                "total", fleetRepository.count(),
                "available", fleetRepository.findAvailableVehicles().size(),
                "maintenanceDue", fleetRepository.findVehiclesDueForMaintenance().size()));

        return ReportResponse.builder()
                .reportName("Operations Dashboard Summary")
                .generatedAt(now())
                .summary(summary)
                .build();
    }
}