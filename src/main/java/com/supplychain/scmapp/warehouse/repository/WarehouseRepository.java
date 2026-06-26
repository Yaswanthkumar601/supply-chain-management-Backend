package com.supplychain.scmapp.warehouse.repository;

import com.supplychain.scmapp.warehouse.model.Warehouse;
import com.supplychain.scmapp.warehouse.model.WarehouseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    Optional<Warehouse> findByWarehouseCode(String warehouseCode);

    boolean existsByWarehouseCode(String warehouseCode);

    Page<Warehouse> findByStatus(WarehouseStatus status, Pageable pageable);

    Page<Warehouse> findByCityIgnoreCase(String city, Pageable pageable);

    Page<Warehouse> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT w FROM Warehouse w WHERE w.usedCapacity >= w.totalCapacity")
    List<Warehouse> findFullWarehouses();

    @Query("SELECT w FROM Warehouse w WHERE (w.usedCapacity * 100.0 / w.totalCapacity) >= 80")
    List<Warehouse> findNearlyFullWarehouses();
}