package com.supplychain.scmapp.logistics.repository;

import com.supplychain.scmapp.logistics.model.Shipment;
import com.supplychain.scmapp.logistics.model.ShipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LogisticsRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    Optional<Shipment> findByOrderId(Long orderId);

    Page<Shipment> findByStatus(ShipmentStatus status, Pageable pageable);

    Page<Shipment> findByCarrierNameContainingIgnoreCase(String carrier, Pageable pageable);

    boolean existsByOrderId(Long orderId);

    @Query("SELECT s FROM Shipment s WHERE s.status NOT IN ('DELIVERED', 'RETURNED', 'FAILED_DELIVERY')")
    List<Shipment> findActiveShipments();

    @Query("SELECT s FROM Shipment s WHERE s.estimatedDelivery < CURRENT_TIMESTAMP AND s.status NOT IN ('DELIVERED', 'RETURNED')")
    List<Shipment> findDelayedShipments();
}