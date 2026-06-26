package com.supplychain.scmapp.warehouse.service;

import com.supplychain.scmapp.common.exception.ResourceNotFoundException;
import com.supplychain.scmapp.warehouse.dto.CapacityUpdateRequest;
import com.supplychain.scmapp.warehouse.dto.WarehouseRequest;
import com.supplychain.scmapp.warehouse.dto.WarehouseResponse;
import com.supplychain.scmapp.warehouse.model.Warehouse;
import com.supplychain.scmapp.warehouse.model.WarehouseStatus;
import com.supplychain.scmapp.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public WarehouseResponse createWarehouse(WarehouseRequest request) {
        Warehouse warehouse = Warehouse.builder()
                .name(request.getName())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .managerName(request.getManagerName())
                .managerEmail(request.getManagerEmail())
                .phone(request.getPhone())
                .totalCapacity(request.getTotalCapacity())
                .usedCapacity(request.getUsedCapacity() != null ? request.getUsedCapacity() : 0)
                .status(WarehouseStatus.ACTIVE)
                .notes(request.getNotes())
                .build();

        return mapToResponse(warehouseRepository.save(warehouse));
    }

    public Page<WarehouseResponse> getAllWarehouses(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return warehouseRepository.findAll(pageable).map(this::mapToResponse);
    }

    public WarehouseResponse getWarehouseById(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));
        return mapToResponse(warehouse);
    }

    public WarehouseResponse getWarehouseByCode(String code) {
        Warehouse warehouse = warehouseRepository.findByWarehouseCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "code", code));
        return mapToResponse(warehouse);
    }

    public WarehouseResponse updateWarehouse(Long id, WarehouseRequest request) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));

        warehouse.setName(request.getName());
        warehouse.setAddress(request.getAddress());
        warehouse.setCity(request.getCity());
        warehouse.setState(request.getState());
        warehouse.setCountry(request.getCountry());
        warehouse.setManagerName(request.getManagerName());
        warehouse.setManagerEmail(request.getManagerEmail());
        warehouse.setPhone(request.getPhone());
        warehouse.setTotalCapacity(request.getTotalCapacity());
        warehouse.setNotes(request.getNotes());

        return mapToResponse(warehouseRepository.save(warehouse));
    }

    public WarehouseResponse updateCapacity(Long id, CapacityUpdateRequest request) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));

        if (request.getUsedCapacity() > warehouse.getTotalCapacity()) {
            throw new RuntimeException("Used capacity cannot exceed total capacity of "
                    + warehouse.getTotalCapacity());
        }

        warehouse.setUsedCapacity(request.getUsedCapacity());

        if (warehouse.getUsedCapacity() >= warehouse.getTotalCapacity()) {
            warehouse.setStatus(WarehouseStatus.FULL);
        } else if (warehouse.getStatus() == WarehouseStatus.FULL) {
            warehouse.setStatus(WarehouseStatus.ACTIVE);
        }

        return mapToResponse(warehouseRepository.save(warehouse));
    }

    public WarehouseResponse updateStatus(Long id, String status) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));

        try {
            warehouse.setStatus(WarehouseStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }

        return mapToResponse(warehouseRepository.save(warehouse));
    }

    public Page<WarehouseResponse> getWarehousesByStatus(String status, int page, int size) {
        try {
            WarehouseStatus warehouseStatus = WarehouseStatus.valueOf(status.toUpperCase());
            Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
            return warehouseRepository.findByStatus(warehouseStatus, pageable)
                    .map(this::mapToResponse);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }
    }

    public Page<WarehouseResponse> searchWarehouses(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return warehouseRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(this::mapToResponse);
    }

    public List<WarehouseResponse> getFullWarehouses() {
        return warehouseRepository.findFullWarehouses()
                .stream().map(this::mapToResponse).toList();
    }

    public List<WarehouseResponse> getNearlyFullWarehouses() {
        return warehouseRepository.findNearlyFullWarehouses()
                .stream().map(this::mapToResponse).toList();
    }

    public void deleteWarehouse(Long id) {
        if (!warehouseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Warehouse", "id", id);
        }
        warehouseRepository.deleteById(id);
    }

    private WarehouseResponse mapToResponse(Warehouse warehouse) {
        return WarehouseResponse.builder()
                .id(warehouse.getId())
                .warehouseCode(warehouse.getWarehouseCode())
                .name(warehouse.getName())
                .address(warehouse.getAddress())
                .city(warehouse.getCity())
                .state(warehouse.getState())
                .country(warehouse.getCountry())
                .managerName(warehouse.getManagerName())
                .managerEmail(warehouse.getManagerEmail())
                .phone(warehouse.getPhone())
                .totalCapacity(warehouse.getTotalCapacity())
                .usedCapacity(warehouse.getUsedCapacity())
                .availableCapacity(warehouse.getAvailableCapacity())
                .occupancyPercentage(warehouse.getOccupancyPercentage())
                .status(warehouse.getStatus())
                .notes(warehouse.getNotes())
                .createdAt(warehouse.getCreatedAt())
                .updatedAt(warehouse.getUpdatedAt())
                .build();
    }
}