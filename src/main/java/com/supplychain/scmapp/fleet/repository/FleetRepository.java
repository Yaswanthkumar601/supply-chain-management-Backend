package com.supplychain.scmapp.fleet.repository;

import com.supplychain.scmapp.fleet.model.Vehicle;
import com.supplychain.scmapp.fleet.model.VehicleStatus;
import com.supplychain.scmapp.fleet.model.VehicleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FleetRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByVehicleNumber(String vehicleNumber);

    boolean existsByVehicleNumber(String vehicleNumber);

    Page<Vehicle> findByStatus(VehicleStatus status, Pageable pageable);

    Page<Vehicle> findByType(VehicleType type, Pageable pageable);

    @Query("SELECT v FROM Vehicle v WHERE v.nextMaintenanceDue < CURRENT_TIMESTAMP AND v.status != 'UNDER_MAINTENANCE'")
    List<Vehicle> findVehiclesDueForMaintenance();

    @Query("SELECT v FROM Vehicle v WHERE v.insuranceExpiry < CURRENT_TIMESTAMP")
    List<Vehicle> findVehiclesWithExpiredInsurance();

    @Query("SELECT v FROM Vehicle v WHERE v.status = 'AVAILABLE'")
    List<Vehicle> findAvailableVehicles();
}