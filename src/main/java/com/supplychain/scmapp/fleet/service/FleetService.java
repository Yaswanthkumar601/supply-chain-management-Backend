package com.supplychain.scmapp.fleet.service;

import com.supplychain.scmapp.common.exception.ResourceNotFoundException;
import com.supplychain.scmapp.fleet.dto.MaintenanceRequest;
import com.supplychain.scmapp.fleet.dto.VehicleRequest;
import com.supplychain.scmapp.fleet.dto.VehicleResponse;
import com.supplychain.scmapp.fleet.model.Vehicle;
import com.supplychain.scmapp.fleet.model.VehicleStatus;
import com.supplychain.scmapp.fleet.model.VehicleType;
import com.supplychain.scmapp.fleet.repository.FleetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FleetService {

    private final FleetRepository fleetRepository;

    public VehicleResponse addVehicle(VehicleRequest request) {
        if (fleetRepository.existsByVehicleNumber(request.getVehicleNumber())) {
            throw new RuntimeException("Vehicle number already exists: " + request.getVehicleNumber());
        }

        VehicleType type;
        try {
            type = VehicleType.valueOf(request.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid vehicle type: " + request.getType());
        }

        Vehicle vehicle = Vehicle.builder()
                .vehicleNumber(request.getVehicleNumber())
                .make(request.getMake())
                .model(request.getModel())
                .year(request.getYear())
                .type(type)
                .capacityTons(request.getCapacityTons())
                .assignedDriverName(request.getAssignedDriverName())
                .assignedDriverPhone(request.getAssignedDriverPhone())
                .currentOdometerKm(request.getCurrentOdometerKm())
                .lastMaintenanceDate(request.getLastMaintenanceDate())
                .nextMaintenanceDue(request.getNextMaintenanceDue())
                .insuranceNumber(request.getInsuranceNumber())
                .insuranceExpiry(request.getInsuranceExpiry())
                .notes(request.getNotes())
                .status(VehicleStatus.AVAILABLE)
                .build();

        return mapToResponse(fleetRepository.save(vehicle));
    }

    public Page<VehicleResponse> getAllVehicles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("vehicleNumber").ascending());
        return fleetRepository.findAll(pageable).map(this::mapToResponse);
    }

    public VehicleResponse getVehicleById(Long id) {
        Vehicle vehicle = fleetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", id));
        return mapToResponse(vehicle);
    }

    public VehicleResponse getVehicleByNumber(String vehicleNumber) {
        Vehicle vehicle = fleetRepository.findByVehicleNumber(vehicleNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "vehicleNumber", vehicleNumber));
        return mapToResponse(vehicle);
    }

    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        Vehicle vehicle = fleetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", id));

        VehicleType type;
        try {
            type = VehicleType.valueOf(request.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid vehicle type: " + request.getType());
        }

        vehicle.setMake(request.getMake());
        vehicle.setModel(request.getModel());
        vehicle.setYear(request.getYear());
        vehicle.setType(type);
        vehicle.setCapacityTons(request.getCapacityTons());
        vehicle.setAssignedDriverName(request.getAssignedDriverName());
        vehicle.setAssignedDriverPhone(request.getAssignedDriverPhone());
        vehicle.setInsuranceNumber(request.getInsuranceNumber());
        vehicle.setInsuranceExpiry(request.getInsuranceExpiry());
        vehicle.setNotes(request.getNotes());

        return mapToResponse(fleetRepository.save(vehicle));
    }

    public VehicleResponse updateStatus(Long id, String status) {
        Vehicle vehicle = fleetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", id));

        try {
            vehicle.setStatus(VehicleStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }

        return mapToResponse(fleetRepository.save(vehicle));
    }

    public VehicleResponse recordMaintenance(Long id, MaintenanceRequest request) {
        Vehicle vehicle = fleetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", id));

        vehicle.setLastMaintenanceDate(request.getLastMaintenanceDate());
        vehicle.setNextMaintenanceDue(request.getNextMaintenanceDue());
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        if (request.getCurrentOdometerKm() != null) {
            vehicle.setCurrentOdometerKm(request.getCurrentOdometerKm());
        }
        if (request.getNotes() != null) {
            vehicle.setNotes(request.getNotes());
        }

        return mapToResponse(fleetRepository.save(vehicle));
    }

    public VehicleResponse assignDriver(Long id, String driverName, String driverPhone) {
        Vehicle vehicle = fleetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", id));

        vehicle.setAssignedDriverName(driverName);
        vehicle.setAssignedDriverPhone(driverPhone);

        return mapToResponse(fleetRepository.save(vehicle));
    }

    public Page<VehicleResponse> getVehiclesByStatus(String status, int page, int size) {
        try {
            VehicleStatus vehicleStatus = VehicleStatus.valueOf(status.toUpperCase());
            Pageable pageable = PageRequest.of(page, size, Sort.by("vehicleNumber").ascending());
            return fleetRepository.findByStatus(vehicleStatus, pageable).map(this::mapToResponse);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status: " + status);
        }
    }

    public List<VehicleResponse> getAvailableVehicles() {
        return fleetRepository.findAvailableVehicles()
                .stream().map(this::mapToResponse).toList();
    }

    public List<VehicleResponse> getVehiclesDueForMaintenance() {
        return fleetRepository.findVehiclesDueForMaintenance()
                .stream().map(this::mapToResponse).toList();
    }

    public List<VehicleResponse> getVehiclesWithExpiredInsurance() {
        return fleetRepository.findVehiclesWithExpiredInsurance()
                .stream().map(this::mapToResponse).toList();
    }

    public void deleteVehicle(Long id) {
        if (!fleetRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle", "id", id);
        }
        fleetRepository.deleteById(id);
    }

    private VehicleResponse mapToResponse(Vehicle vehicle) {
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .vehicleNumber(vehicle.getVehicleNumber())
                .make(vehicle.getMake())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .type(vehicle.getType())
                .capacityTons(vehicle.getCapacityTons())
                .assignedDriverName(vehicle.getAssignedDriverName())
                .assignedDriverPhone(vehicle.getAssignedDriverPhone())
                .status(vehicle.getStatus())
                .currentOdometerKm(vehicle.getCurrentOdometerKm())
                .lastMaintenanceDate(vehicle.getLastMaintenanceDate())
                .nextMaintenanceDue(vehicle.getNextMaintenanceDue())
                .insuranceNumber(vehicle.getInsuranceNumber())
                .insuranceExpiry(vehicle.getInsuranceExpiry())
                .notes(vehicle.getNotes())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }
}